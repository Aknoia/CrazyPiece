package crazypiece.bounty;

/** Che cosa fa salire una taglia. La pagina Taglia mostra questa stessa tabella. */
public enum Deed {
    /** Per ogni XP che vale quel marine. */
    BEAT_MARINE(20_000),
    /** Per ogni grado di quel giocatore. */
    BEAT_MARINE_PLAYER(1_000_000),
    /** Un decimo della sua taglia: qui non c'è una cifra. */
    BEAT_WANTED(0),
    HIT_DRAGON(50_000_000),
    /** Per ogni grado che si aveva. */
    DESERT(1_000_000),
    EXPOSED(5_000_000);

    private final long raise;

    Deed(long raise) {
        this.raise = raise;
    }

    public long raise() {
        return raise;
    }
}
