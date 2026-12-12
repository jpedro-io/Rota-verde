package br.edu.ifba.rotaverse.model;

import java.time.LocalDateTime;

/** Item da fila de espera */
public class FilaEsperaItem {
    private Long id;
    private Long categoriaId;
    private Long reservaId;
    private int ordem;
    private LocalDateTime entrouEm;

    public FilaEsperaItem() { }

    public FilaEsperaItem(Long id, Long categoriaId, Long reservaId, int ordem, LocalDateTime entrouEm) {
        this.id = id;
        this.categoriaId = categoriaId;
        this.reservaId = reservaId;
        this.ordem = ordem;
        this.entrouEm = entrouEm;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public Long getReservaId() { return reservaId; }
    public void setReservaId(Long reservaId) { this.reservaId = reservaId; }

    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }

    public LocalDateTime getEntrouEm() { return entrouEm; }
    public void setEntrouEm(LocalDateTime entrouEm) { this.entrouEm = entrouEm; }
}