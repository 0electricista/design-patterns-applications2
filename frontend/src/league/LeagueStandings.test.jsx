import { render, screen, within } from "../test-utils";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { server } from "../mocks/server";
import LeagueStandings from "./LeagueStandings";

// La API devuelve los clubes SIN ordenar
const standings = [
    { club: "Torre de Malaga", played: 2, won: 0, drawn: 1, lost: 1, points: 1 },
    { club: "Caballo Gaditano", played: 3, won: 2, drawn: 0, lost: 1, points: 4 },
    { club: "Dama Onubense", played: 2, won: 0, drawn: 0, lost: 2, points: 0 },
    { club: "Club Ajedrez Sevilla", played: 3, won: 3, drawn: 0, lost: 0, points: 6 },
    { club: "Alfil Cordobes", played: 3, won: 0, drawn: 1, lost: 2, points: 1 },
    { club: "Ajedrez Triana", played: 3, won: 2, drawn: 0, lost: 1, points: 4 },
];

function ok() {
    server.use(http.get("*/api/v1/league/standings", () => HttpResponse.json(standings)));
}

function dataRows() {
    const table = screen.getByRole("table", { name: "standings" });
    return within(table).getAllByRole("row").slice(1); // sin la cabecera
}

describe("LeagueStandings", () => {
    test("muestra el título y las cabeceras de la tabla", async () => {
        ok();
        render(<LeagueStandings />);
        expect(await screen.findByRole("heading", { name: "Clasificación" })).toBeInTheDocument();
        const table = await screen.findByRole("table", { name: "standings" });
        for (const h of ["Pos", "Club", "PJ", "Puntos"])
            expect(within(table).getByRole("columnheader", { name: h })).toBeInTheDocument();
    });

    test("ordena por puntos (desc) y desempata por nombre (asc)", async () => {
        ok();
        render(<LeagueStandings />);
        await screen.findByRole("table", { name: "standings" });
        const rows = dataRows();
        expect(rows).toHaveLength(6);
        const clubs = rows.map((r) => within(r).getAllByRole("cell")[1].textContent);
        expect(clubs).toEqual([
            "Club Ajedrez Sevilla",
            "Ajedrez Triana",
            "Caballo Gaditano",
            "Alfil Cordobes",
            "Torre de Malaga",
            "Dama Onubense",
        ]);
        const first = within(rows[0]).getAllByRole("cell").map((c) => c.textContent);
        expect(first).toEqual(["1", "Club Ajedrez Sevilla", "3", "6"]);
    });

    test("muestra el líder", async () => {
        ok();
        render(<LeagueStandings />);
        expect(await screen.findByText("Líder: Club Ajedrez Sevilla")).toBeInTheDocument();
    });

    test("filtra por nombre sin distinguir mayúsculas y conserva la posición real", async () => {
        ok();
        const user = userEvent.setup();
        render(<LeagueStandings />);
        await screen.findByRole("table", { name: "standings" });
        await user.type(screen.getByRole("textbox", { name: "search" }), "TORRE");
        const rows = dataRows();
        expect(rows).toHaveLength(1);
        const cells = within(rows[0]).getAllByRole("cell").map((c) => c.textContent);
        expect(cells).toEqual(["5", "Torre de Malaga", "2", "1"]);
        // El líder no cambia al filtrar
        expect(screen.getByText("Líder: Club Ajedrez Sevilla")).toBeInTheDocument();
    });

    test("muestra un mensaje si ningún club coincide", async () => {
        ok();
        const user = userEvent.setup();
        render(<LeagueStandings />);
        await screen.findByRole("table", { name: "standings" });
        await user.type(screen.getByRole("textbox", { name: "search" }), "xyz");
        expect(screen.getByText("Ningún club coincide con la búsqueda")).toBeInTheDocument();
        expect(screen.queryByRole("table", { name: "standings" })).not.toBeInTheDocument();
    });

    test("muestra una alerta si la petición falla", async () => {
        server.use(
            http.get("*/api/v1/league/standings", () =>
                HttpResponse.json({ message: "error" }, { status: 500 })
            )
        );
        render(<LeagueStandings />);
        const alert = await screen.findByRole("alert");
        expect(alert).toHaveTextContent("No se pudo cargar la clasificación");
        expect(screen.queryByRole("table")).not.toBeInTheDocument();
    });
});
