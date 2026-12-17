import { render, screen, within } from "../test-utils";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { server } from "../mocks/server";
import PuzzleList from "./PuzzleList";

const puzzles = [
    { id: 1, title: "Mate del pasillo", theme: "MATE", rating: 1200 },
    { id: 2, title: "Horquilla de caballo", theme: "FORK", rating: 1450 },
    { id: 3, title: "Clavada absoluta", theme: "PIN", rating: 1600 },
    { id: 4, title: "Final de torres", theme: "ENDGAME", rating: 1900 },
    { id: 5, title: "Mate de Anastasia", theme: "MATE", rating: 2100 },
    { id: 6, title: "Doble ataque de dama", theme: "FORK", rating: 1750 },
    { id: 7, title: "Mate de Boden", theme: "MATE", rating: 1850 },
];

function ok(data = puzzles) {
    server.use(http.get("*/api/v1/puzzles", () => HttpResponse.json(data)));
}

function titles() {
    const table = screen.getByRole("table", { name: "puzzles" });
    return within(table)
        .getAllByRole("row")
        .slice(1)
        .map((r) => within(r).getAllByRole("cell")[0].textContent);
}

describe("PuzzleList", () => {
    test("muestra la primera página con 3 puzzles y las cabeceras", async () => {
        ok();
        render(<PuzzleList />);
        const table = await screen.findByRole("table", { name: "puzzles" });
        for (const h of ["Título", "Tema", "Rating"])
            expect(within(table).getByRole("columnheader", { name: h })).toBeInTheDocument();
        expect(titles()).toEqual(["Mate del pasillo", "Horquilla de caballo", "Clavada absoluta"]);
        expect(screen.getByText("Página 1 de 3")).toBeInTheDocument();
    });

    test("los botones de paginación se habilitan y deshabilitan en los extremos", async () => {
        ok();
        const user = userEvent.setup();
        render(<PuzzleList />);
        await screen.findByRole("table", { name: "puzzles" });
        const prev = screen.getByRole("button", { name: "Anterior" });
        const next = screen.getByRole("button", { name: "Siguiente" });
        expect(prev).toBeDisabled();
        expect(next).toBeEnabled();

        await user.click(next);
        expect(screen.getByText("Página 2 de 3")).toBeInTheDocument();
        expect(titles()).toEqual(["Final de torres", "Mate de Anastasia", "Doble ataque de dama"]);
        expect(prev).toBeEnabled();

        await user.click(next);
        expect(screen.getByText("Página 3 de 3")).toBeInTheDocument();
        expect(titles()).toEqual(["Mate de Boden"]);
        expect(next).toBeDisabled();

        await user.click(prev);
        expect(screen.getByText("Página 2 de 3")).toBeInTheDocument();
    });

    test("filtrar por tema vuelve a la primera página", async () => {
        ok();
        const user = userEvent.setup();
        render(<PuzzleList />);
        await screen.findByRole("table", { name: "puzzles" });
        await user.click(screen.getByRole("button", { name: "Siguiente" }));
        await user.selectOptions(screen.getByRole("combobox", { name: "theme-filter" }), "MATE");
        expect(titles()).toEqual(["Mate del pasillo", "Mate de Anastasia", "Mate de Boden"]);
        expect(screen.getByText("Página 1 de 1")).toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Siguiente" })).toBeDisabled();
    });

    test("el desplegable tiene las opciones en orden", async () => {
        ok();
        render(<PuzzleList />);
        const select = await screen.findByRole("combobox", { name: "theme-filter" });
        const values = within(select).getAllByRole("option").map((o) => o.value);
        expect(values).toEqual(["ALL", "MATE", "FORK", "PIN", "ENDGAME"]);
        expect(select).toHaveValue("ALL");
    });

    test("muestra un mensaje si no hay puzzles del tema elegido", async () => {
        ok(puzzles.filter((p) => p.theme !== "PIN"));
        const user = userEvent.setup();
        render(<PuzzleList />);
        await screen.findByRole("table", { name: "puzzles" });
        await user.selectOptions(screen.getByRole("combobox", { name: "theme-filter" }), "PIN");
        expect(screen.getByText("No hay puzzles")).toBeInTheDocument();
        expect(screen.queryByRole("table", { name: "puzzles" })).not.toBeInTheDocument();
        expect(screen.queryByRole("button", { name: "Siguiente" })).not.toBeInTheDocument();
    });

    test("muestra una alerta si la petición falla", async () => {
        server.use(http.get("*/api/v1/puzzles", () => HttpResponse.json({}, { status: 500 })));
        render(<PuzzleList />);
        expect(await screen.findByRole("alert")).toHaveTextContent("No se pudieron cargar los puzzles");
        expect(screen.queryByRole("table")).not.toBeInTheDocument();
    });
});
