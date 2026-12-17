import { useEffect, useState } from "react";
import tokenService from "../services/token.service";

const MAX = 200;

export default function BroadcastChat({ broadcastId }) {
    const [messages, setMessages] = useState([]);
    const [text, setText] = useState("");
    const [error, setError] = useState(null);

    const url = `/api/v1/broadcasts/${broadcastId}/messages`;
    const headers = {
        Authorization: `Bearer ${tokenService.getLocalAccessToken()}`,
        "Content-Type": "application/json",
    };

    useEffect(() => {
        fetch(url, { headers })
            .then((r) => r.json())
            .then((data) => setMessages(data));
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [broadcastId]);

    async function send() {
        const response = await fetch(url, { method: "POST", headers, body: JSON.stringify({ text }) });
        if (response.status === 201) {
            const created = await response.json();
            setMessages((prev) => [...prev, created]);
            setText("");
            setError(null);
        } else if (response.status === 409) {
            setError("La retransmisión todavía no ha empezado");
        } else {
            setError("Mensaje no válido");
        }
    }

    const disabled = text.trim().length === 0 || text.length > MAX;

    return (
        <div>
            {messages.length === 0 ? (
                <p>Todavía no hay mensajes</p>
            ) : (
                <ul aria-label="messages">
                    {messages.map((m) => (
                        <li key={m.id}>
                            {m.author}: {m.text}
                        </li>
                    ))}
                </ul>
            )}
            {error && <div role="alert">{error}</div>}
            <textarea aria-label="new-message" value={text} onChange={(e) => setText(e.target.value)} />
            <span aria-label="char-count">
                {text.length}/{MAX}
            </span>
            <button disabled={disabled} onClick={send}>
                Enviar
            </button>
        </div>
    );
}
