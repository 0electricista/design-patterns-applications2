import { useEffect, useState } from "react";
import tokenService from "../services/token.service";

const PAGE_SIZE = 3;
const THEMES = ["ALL", "MATE", "FORK", "PIN", "ENDGAME"];

export default function PuzzleList() {
    const [puzzles, setPuzzles] = useState(null);
    const [error, setError] = useState(null);
    const [theme, setTheme] = useState("ALL");
    const [page, setPage] = useState(1);

    useEffect(() => {
        const jwt = tokenService.getLocalAccessToken();
        fetch("/api/v1/puzzles", {
            headers: { Authorization: `Bearer ${jwt}`, "Content-Type": "application/json" },
        })
            .then((response) => {
                if (!response.ok) throw new Error("No se pudieron cargar los puzzles");
                return response.json();
            })
            .then((data) => setPuzzles(data))
            .catch((e) => setError(e.message));
    }, []);

    if (error) return <div role="alert">{error}</div>;
    if (!puzzles) return <p>Cargando...</p>;

    const filtered = theme === "ALL" ? puzzles : puzzles.filter((p) => p.theme === theme);
    const totalPages = Math.ceil(filtered.length / PAGE_SIZE);
    const visible = filtered.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

    function changeTheme(e) {
        setTheme(e.target.value);
        setPage(1);
    }

    return (
        <div>
            <select aria-label="theme-filter" value={theme} onChange={changeTheme}>
                {THEMES.map((t) => (
                    <option key={t} value={t}>
                        {t}
                    </option>
                ))}
            </select>
            {filtered.length === 0 ? (
                <p>No hay puzzles</p>
            ) : (
                <>
                    <table aria-label="puzzles">
                        <thead>
                            <tr>
                                <th>Título</th>
                                <th>Tema</th>
                                <th>Rating</th>
                            </tr>
                        </thead>
                        <tbody>
                            {visible.map((p) => (
                                <tr key={p.id}>
                                    <td>{p.title}</td>
                                    <td>{p.theme}</td>
                                    <td>{p.rating}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                    <button disabled={page === 1} onClick={() => setPage(page - 1)}>
                        Anterior
                    </button>
                    <span>
                        Página {page} de {totalPages}
                    </span>
                    <button disabled={page === totalPages} onClick={() => setPage(page + 1)}>
                        Siguiente
                    </button>
                </>
            )}
        </div>
    );
}
