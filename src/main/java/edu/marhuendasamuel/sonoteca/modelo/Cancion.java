package edu.marhuendasamuel.sonoteca.modelo;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

/**
 * Una canción. Pertenece a un {@link Album} (y, a través de él, a un artista y un género).
 */
@Entity
@Table(name = "canciones")
public class Cancion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String titulo;

    @Column(name = "duracion_segundos")
    private int duracionSegundos;

    @Column(name = "numero_pista")
    private int numeroPista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id")
    private Album album;

    public Cancion() {
    }

    public Cancion(String titulo, int duracionSegundos, int numeroPista, Album album) {
        this.titulo = titulo;
        this.duracionSegundos = duracionSegundos;
        this.numeroPista = numeroPista;
        this.album = album;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getDuracionSegundos() {
        return duracionSegundos;
    }

    public void setDuracionSegundos(int duracionSegundos) {
        this.duracionSegundos = duracionSegundos;
    }

    public int getNumeroPista() {
        return numeroPista;
    }

    public void setNumeroPista(int numeroPista) {
        this.numeroPista = numeroPista;
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    @Override
    public String toString() {
        return titulo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cancion)) return false;
        Cancion cancion = (Cancion) o;
        return id == cancion.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
