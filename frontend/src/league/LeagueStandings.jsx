import { useEffect, useState } from "react";
import tokenService from "../services/token.service";

export default function LeagueStandings() {
    const [standings, setStandings] = useState(null);
    const [error, setError] = useState(null);
    const [search, setSearch] = useState("");

    useEffect(() => {
        const jwt = tokenService.getLocalAccessToken();
        fetch("/api/v1/league/standings", {
            headers: { Authorization: `Bearer ${jwt}`, "Content-Type": "application/json" },
        })
            .then((response) => {
                if (!response.ok) throw new Error("No se pudo cargar la clasificación");
                return response.json();
            })
            .then((data) => {
                // Ordenamos UNA vez y guardamos la posición real antes de filtrar
                const sorted = [...data]
                    .sort((a, b) => b.points - a.points || a.club.localeCompare(b.club))
                    .map((row, i) => ({ ...row, pos: i + 1 }));
                setStandings(sorted);
            })
            .catch((e) => setError(e.message));
    }, []);

    if (error) return <div role="alert">{error}</div>;
    if (!standings) return <p>Cargando...</p>;

    const visible = standings.filter((r) => r.club.toLowerCase().includes(search.toLowerCase()));

    return (
        <div>
            <h2>Clasificación</h2>
            {standings.length > 0 && <p>Líder: {standings[0].club}</p>}
            <input aria-label="search" value={search} onChange={(e) => setSearch(e.target.value)} />
            {visible.length === 0 ? (
                <p>Ningún club coincide con la búsqueda</p>
            ) : (
                <table aria-label="standings">
                    <thead>
                        <tr>
                            <th>Pos</th>
                            <th>Club</th>
                            <th>PJ</th>
                            <th>Puntos</th>
                        </tr>
                    </thead>
                    <tbody>
                        {visible.map((r) => (
                            <tr key={r.club}>
                                <td>{r.pos}</td>
                                <td>{r.club}</td>
                                <td>{r.played}</td>
                                <td>{r.points}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            )}
        </div>
    );
}
