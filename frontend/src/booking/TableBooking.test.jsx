import { render, screen, within } from "../test-utils";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { server } from "../mocks/server";
import TableBooking from "./TableBooking";

const tables = [
    { id: 1, code: "M1", tableType: "STANDARD", hourlyRate: 4.0 },
    { id: 3, code: "T1", tableType: "TOURNAMENT", hourlyRate: 6.0 },
    { id: 4, code: "V1", tableType: "VIP", hourlyRate: 10.5 },
];

let lastBody = null;

beforeEach(() => {
    lastBody = null;
    server.use(
        http.get("*/api/v1/tables", () => HttpResponse.json(tables)),
        http.post("*/api/v1/bookings", async ({ request }) => {
            lastBody = await request.json();
            if (lastBody.tableId === 4)
                return HttpResponse.json({ message: "ocupada" }, { status: 409 });
            return HttpResponse.json({ id: 120, ...lastBody }, { status: 201 });
        })
    );
});

async function setHours(user, value) {
    const input = screen.getByRole("spinbutton", { name: "hours" });
    await user.clear(input);
    await user.type(input, String(value));
}

describe("TableBooking", () => {
    test("muestra las mesas en el desplegable con código y tipo", async () => {
        render(<TableBooking />);
        const select = await screen.findByRole("combobox", { name: "table" });
        await screen.findByRole("option", { name: "M1 (STANDARD)" });
        const options = within(select).getAllByRole("option");
        expect(options.map((o) => o.textContent)).toEqual(["M1 (STANDARD)", "T1 (TOURNAMENT)", "V1 (VIP)"]);
        expect(options.map((o) => o.value)).toEqual(["1", "3", "4"]);
    });

    test("calcula el precio con la primera mesa y 1 hora por defecto", async () => {
        render(<TableBooking />);
        await screen.findByRole("option", { name: "M1 (STANDARD)" });
        expect(screen.getByRole("spinbutton", { name: "hours" })).toHaveValue(1);
        expect(screen.getByText("Precio: 4.00 €")).toBeInTheDocument();
    });

    test("actualiza el precio al cambiar mesa y horas", async () => {
        const user = userEvent.setup();
        render(<TableBooking />);
        await screen.findByRole("option", { name: "V1 (VIP)" });
        await user.selectOptions(screen.getByRole("combobox", { name: "table" }), "4");
        await setHours(user, 3);
        expect(screen.getByText("Precio: 31.50 €")).toBeInTheDocument();
    });

    test("deshabilita el botón si las horas no están entre 1 y 3", async () => {
        const user = userEvent.setup();
        render(<TableBooking />);
        await screen.findByRole("option", { name: "M1 (STANDARD)" });
        const button = screen.getByRole("button", { name: "Reservar" });
        expect(button).toBeEnabled();
        await setHours(user, 4);
        expect(button).toBeDisabled();
        await setHours(user, 0);
        expect(button).toBeDisabled();
        await setHours(user, 3);
        expect(button).toBeEnabled();
    });

    test("envía la reserva y muestra la confirmación", async () => {
        const user = userEvent.setup();
        render(<TableBooking />);
        await screen.findByRole("option", { name: "T1 (TOURNAMENT)" });
        await user.selectOptions(screen.getByRole("combobox", { name: "table" }), "3");
        await setHours(user, 2);
        await user.click(screen.getByRole("button", { name: "Reservar" }));
        expect(await screen.findByText("Reserva confirmada (id 120)")).toBeInTheDocument();
        expect(lastBody).toEqual({ tableId: 3, hours: 2 });
        expect(screen.queryByRole("alert")).not.toBeInTheDocument();
    });

    test("muestra una alerta si la reserva falla", async () => {
        const user = userEvent.setup();
        render(<TableBooking />);
        await screen.findByRole("option", { name: "V1 (VIP)" });
        await user.selectOptions(screen.getByRole("combobox", { name: "table" }), "4");
        await user.click(screen.getByRole("button", { name: "Reservar" }));
        expect(await screen.findByRole("alert")).toHaveTextContent("No se pudo reservar");
        expect(screen.queryByText(/Reserva confirmada/)).not.toBeInTheDocument();
    });
});
