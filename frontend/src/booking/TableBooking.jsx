import { useEffect, useState } from "react";
import tokenService from "../services/token.service";

export default function TableBooking() {
    const [tables, setTables] = useState([]);
    const [tableId, setTableId] = useState("");
    const [hours, setHours] = useState(1);
    const [confirmation, setConfirmation] = useState(null);
    const [error, setError] = useState(null);

    const headers = {
        Authorization: `Bearer ${tokenService.getLocalAccessToken()}`,
        "Content-Type": "application/json",
    };

    useEffect(() => {
        fetch("/api/v1/tables", { headers })
            .then((r) => r.json())
            .then((data) => {
                setTables(data);
                if (data.length > 0) setTableId(String(data[0].id));
            });
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    const table = tables.find((t) => String(t.id) === tableId);
    const valid = hours >= 1 && hours <= 3;
    const price = table ? table.hourlyRate * hours : 0;

    async function book() {
        setConfirmation(null);
        setError(null);
        const response = await fetch("/api/v1/bookings", {
            method: "POST",
            headers,
            body: JSON.stringify({ tableId: Number(tableId), hours: Number(hours) }),
        });
        if (response.status === 201) {
            const created = await response.json();
            setConfirmation(`Reserva confirmada (id ${created.id})`);
        } else {
            setError("No se pudo reservar");
        }
    }

    return (
        <div>
            <select aria-label="table" value={tableId} onChange={(e) => setTableId(e.target.value)}>
                {tables.map((t) => (
                    <option key={t.id} value={String(t.id)}>
                        {t.code} ({t.tableType})
                    </option>
                ))}
            </select>
            <input
                type="number"
                aria-label="hours"
                value={hours}
                onChange={(e) => setHours(e.target.value === "" ? "" : Number(e.target.value))}
            />
            <p>Precio: {price.toFixed(2)} €</p>
            <button disabled={!valid} onClick={book}>
                Reservar
            </button>
            {confirmation && <p>{confirmation}</p>}
            {error && <div role="alert">{error}</div>}
        </div>
    );
}
