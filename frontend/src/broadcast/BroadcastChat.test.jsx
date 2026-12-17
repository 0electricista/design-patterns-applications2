import { render, screen, within } from "../test-utils";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { server } from "../mocks/server";
import BroadcastChat from "./BroadcastChat";

const messages = [
    { id: 7, author: "player3", text: "Bandera!" },
    { id: 8, author: "player4", text: "Increible el final de alfiles" },
];

let lastBody = null;

beforeEach(() => {
    lastBody = null;
    server.use(
        http.get("*/api/v1/broadcasts/3/messages", () => HttpResponse.json(messages)),
        http.get("*/api/v1/broadcasts/4/messages", () => HttpResponse.json([])),
        http.get("*/api/v1/broadcasts/5/messages", () => HttpResponse.json([])),
        http.post("*/api/v1/broadcasts/:id/messages", async ({ request, params }) => {
            lastBody = await request.json();
            if (params.id === "5")
                return HttpResponse.json({ message: "not started" }, { status: 409 });
            if (lastBody.text.includes("spam"))
                return HttpResponse.json({ message: "bad" }, { status: 400 });
            return HttpResponse.json(
                { id: 100, broadcastId: Number(params.id), author: "player5", text: lastBody.text },
                { status: 201 }
            );
        })
    );
});

describe("BroadcastChat", () => {
    test("muestra los mensajes existentes", async () => {
        render(<BroadcastChat broadcastId={3} />);
        const list = await screen.findByRole("list", { name: "messages" });
        const items = within(list).getAllByRole("listitem");
        expect(items).toHaveLength(2);
        expect(items[0]).toHaveTextContent("player3: Bandera!");
        expect(items[1]).toHaveTextContent("player4: Increible el final de alfiles");
    });

    test("muestra un aviso si no hay mensajes", async () => {
        render(<BroadcastChat broadcastId={4} />);
        expect(await screen.findByText("Todavía no hay mensajes")).toBeInTheDocument();
        expect(screen.queryByRole("list", { name: "messages" })).not.toBeInTheDocument();
    });

    test("el contador de caracteres y el botón reaccionan al texto", async () => {
        const user = userEvent.setup();
        render(<BroadcastChat broadcastId={3} />);
        await screen.findByRole("list", { name: "messages" });
        const button = screen.getByRole("button", { name: "Enviar" });
        const counter = screen.getByLabelText("char-count");
        expect(counter).toHaveTextContent("0/200");
        expect(button).toBeDisabled();

        const box = screen.getByRole("textbox", { name: "new-message" });
        await user.type(box, "   ");
        expect(counter).toHaveTextContent("3/200");
        expect(button).toBeDisabled(); // solo espacios

        await user.clear(box);
        await user.type(box, "hola");
        expect(counter).toHaveTextContent("4/200");
        expect(button).toBeEnabled();
    });

    test("no permite enviar más de 200 caracteres", async () => {
        const user = userEvent.setup();
        render(<BroadcastChat broadcastId={3} />);
        await screen.findByRole("list", { name: "messages" });
        const box = screen.getByRole("textbox", { name: "new-message" });
        await user.click(box);
        await user.paste("a".repeat(201));
        expect(screen.getByLabelText("char-count")).toHaveTextContent("201/200");
        expect(screen.getByRole("button", { name: "Enviar" })).toBeDisabled();
    });

    test("envía el mensaje, lo añade a la lista y limpia el campo", async () => {
        const user = userEvent.setup();
        render(<BroadcastChat broadcastId={3} />);
        await screen.findByRole("list", { name: "messages" });
        const box = screen.getByRole("textbox", { name: "new-message" });
        await user.type(box, "Buen final");
        await user.click(screen.getByRole("button", { name: "Enviar" }));

        expect(await screen.findByText("player5: Buen final")).toBeInTheDocument();
        expect(lastBody).toEqual({ text: "Buen final" });
        expect(within(screen.getByRole("list", { name: "messages" })).getAllByRole("listitem")).toHaveLength(3);
        expect(box).toHaveValue("");
    });

    test("el primer mensaje hace aparecer la lista", async () => {
        const user = userEvent.setup();
        render(<BroadcastChat broadcastId={4} />);
        await screen.findByText("Todavía no hay mensajes");
        await user.type(screen.getByRole("textbox", { name: "new-message" }), "Primero!");
        await user.click(screen.getByRole("button", { name: "Enviar" }));
        const list = await screen.findByRole("list", { name: "messages" });
        expect(within(list).getAllByRole("listitem")).toHaveLength(1);
        expect(screen.queryByText("Todavía no hay mensajes")).not.toBeInTheDocument();
    });

    test("muestra un error si el servidor rechaza el mensaje (400)", async () => {
        const user = userEvent.setup();
        render(<BroadcastChat broadcastId={3} />);
        await screen.findByRole("list", { name: "messages" });
        const box = screen.getByRole("textbox", { name: "new-message" });
        await user.type(box, "compra spam");
        await user.click(screen.getByRole("button", { name: "Enviar" }));
        expect(await screen.findByRole("alert")).toHaveTextContent("Mensaje no válido");
        expect(box).toHaveValue("compra spam");
        expect(within(screen.getByRole("list", { name: "messages" })).getAllByRole("listitem")).toHaveLength(2);
    });

    test("muestra un error si la retransmisión no ha empezado (409)", async () => {
        const user = userEvent.setup();
        render(<BroadcastChat broadcastId={5} />);
        await screen.findByText("Todavía no hay mensajes");
        await user.type(screen.getByRole("textbox", { name: "new-message" }), "Hola");
        await user.click(screen.getByRole("button", { name: "Enviar" }));
        expect(await screen.findByRole("alert")).toHaveTextContent("La retransmisión todavía no ha empezado");
    });
});
