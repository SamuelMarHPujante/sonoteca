package edu.marhuendasamuel.sonoteca.repositorio.hibernate;

import edu.marhuendasamuel.sonoteca.modelo.Cancion;
import edu.marhuendasamuel.sonoteca.modelo.ListaReproduccion;
import jakarta.persistence.*;

import java.io.Serializable;

/**
 * UNIDAD 4 - EJERCICIO 4.
 * <p>
 * Entidad intermedia de la relación muchos a muchos entre {@code ListaReproduccion}
 * y {@code Cancion}, con el dato adicional "posicion" (la posición que ocupa esa
 * canción dentro de esa lista concreta).
 * <p>
 * TODO: completa las anotaciones siguiendo el ejemplo de "Escribir" visto en la
 * teoría de la unidad 4 (relación M:N con campos adicionales):
 * <ul>
 *     <li>{@code @Entity} sobre la clase.</li>
 *     <li>{@code @EmbeddedId} sobre el atributo {@code id}.</li>
 *     <li>{@code @ManyToOne} + {@code @MapsId("idLista")} + {@code @JoinColumn(name = "lista_id")}
 *         sobre {@code lista}.</li>
 *     <li>{@code @ManyToOne} + {@code @MapsId("idCancion")} + {@code @JoinColumn(name = "cancion_id")}
 *         sobre {@code cancion}.</li>
 * </ul>
 */

@Entity
@Table(name = "lista_cancion")
public class ListaCancion implements Serializable {

    @EmbeddedId
    private ListaCancionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idLista")
    @JoinColumn(name = "lista_id")
    private ListaReproduccion lista;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idCancion")
    @JoinColumn(name = "cancion_id")
    private Cancion cancion;

    @Column(name = "posicion")
    private int posicion;

    public ListaCancion() {
    }

    public ListaCancion(ListaReproduccion lista, Cancion cancion, int posicion) {
        this.id = new ListaCancionId(lista.getId(), cancion.getId());
        this.lista = lista;
        this.cancion = cancion;
        this.posicion = posicion;
    }

    public ListaCancionId getId() {
        return id;
    }

    public void setId(ListaCancionId id) {
        this.id = id;
    }

    public ListaReproduccion getLista() {
        return lista;
    }

    public void setLista(ListaReproduccion lista) {
        this.lista = lista;
    }

    public Cancion getCancion() {
        return cancion;
    }

    public void setCancion(Cancion cancion) {
        this.cancion = cancion;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }
}
