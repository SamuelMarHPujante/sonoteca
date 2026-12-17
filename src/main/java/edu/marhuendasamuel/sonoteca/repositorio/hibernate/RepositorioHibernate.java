package edu.marhuendasamuel.sonoteca.repositorio.hibernate;

import edu.marhuendasamuel.sonoteca.modelo.*;
import edu.marhuendasamuel.sonoteca.repositorio.RepositorioSonoTeca;
import org.hibernate.Hibernate;
import org.hibernate.Session;

import java.util.List;
import java.util.function.Supplier;

/**
 * UNIDAD 4 — Persistencia con Hibernate.
 * <p>
 * Antes de empezar: completa las anotaciones JPA de las clases del paquete
 * {@code modelo} (Genero, Artista, Album, Cancion, ListaReproduccion) y de
 * {@link ListaCancion}/{@link ListaCancionId} (ejercicio 4), y revisa
 * {@code hibernate.cfg.xml}.
 */
public class RepositorioHibernate implements RepositorioSonoTeca {

    //region ---------- Ejercicio 2: CRUD con la API moderna ----------

    @Override
    public void altaCancion(Cancion cancion) {
        HibernateUtil.getSessionFactory().inTransaction(session -> {
            if (cancion.getAlbum() != null) {
                cancion.setAlbum(resolverAlbum(session, cancion.getAlbum()));
            }
            session.persist(cancion);
        });
    }

    private Album resolverAlbum(Session session, Album album) {
        if (album == null) {
            return null;
        }

        if (album.getId() > 0) {
            Album existentePorId = session.find(Album.class, album.getId());
            if (existentePorId != null) {
                return existentePorId;
            }
        }

        String nombreGenero = album.getGenero() != null ? album.getGenero().getNombre() : null;
        Genero genero = buscarOCrear(
                session,
                Genero.class,
                "nombre",
                nombreGenero,
                () -> new Genero(nombreGenero)
        );

        String nombreArtista = album.getArtista() != null ? album.getArtista().getNombre() : null;
        Artista artista = buscarOCrear(
                session,
                Artista.class,
                "nombre",
                nombreArtista,
                () -> new Artista(nombreArtista)
        );

        String tituloAlbum = album.getTitulo();
        if (tituloAlbum == null) {
            return null;
        }

        return session.createQuery("""
            select al from Album al
            where al.titulo = :titulo
              and al.artista = :artista
            """, Album.class)
                .setParameter("titulo", tituloAlbum)
                .setParameter("artista", artista)
                .getResultList()
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    Album nuevo = new Album(tituloAlbum, album.getAnio(), artista, genero);
                    session.persist(nuevo);
                    return nuevo;
                });
    }

    private <T> T buscarOCrear(
            Session session,
            Class<T> entityClass,
            String campo,
            Object valor,
            Supplier<T> creador
    ) {
        if (valor == null) {
            return null;
        }

        String hql = "select e from " + entityClass.getSimpleName() + " e where e." + campo + " = :val";
        return session.createQuery(hql, entityClass)
                .setParameter("val", valor)
                .getResultList()
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    T nueva = creador.get();
                    session.persist(nueva);
                    return nueva;
                });
    }

    /**
     * Busca una canción por su clave primaria.
     */
    public Cancion buscarPorId(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Cancion c = session.find(Cancion.class, id);
            if (c != null && c.getAlbum() != null) {
                Hibernate.initialize(c.getAlbum());
                if (c.getAlbum().getArtista() != null) {
                    Hibernate.initialize(c.getAlbum().getArtista());
                }
                if (c.getAlbum().getGenero() != null) {
                    Hibernate.initialize(c.getAlbum().getGenero());
                }
            }
            return c;
        }
    }

    @Override
    public void actualizarCancion(Cancion cancion) {
        HibernateUtil.getSessionFactory().inTransaction(session -> {
            session.merge(cancion);
        });
    }

    @Override
    public void eliminarCancion(int idCancion) {
        HibernateUtil.getSessionFactory().inTransaction(session -> {
            Cancion c = session.find(Cancion.class, idCancion);
            if (c != null) session.remove(c);
        });
    }

    //endregion

    //region ---------- Ejercicio 3: consultas HQL ----------

    public List<Cancion> cancionesDeAlbum(int idAlbum) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""
                    select c from Cancion c
                    join fetch c.album al
                    join fetch al.artista
                    join fetch al.genero
                    where c.album.id = :idAlbum
                    order by c.numeroPista""", Cancion.class)
                    .setParameter("idAlbum", idAlbum)
                    .getResultList();
        }
    }

    public List<Cancion> cancionesDeArtista(String nombreArtista) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""
                    select c from Cancion c
                    join c.album al
                    join al.artista ar
                    where ar.nombre = :nombre""", Cancion.class)
                    .setParameter("nombre", nombreArtista)
                    .getResultList();
        }
    }

    public List<Artista> artistasSinAlbumes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""   
                    select distinct a from Artista a
                    left join a.albumes al
                    where al is null""", Artista.class)
                    .getResultList();
        }
    }

    @Override
    public List<Cancion> buscarCanciones(String texto) {
        if (texto == null || texto.isBlank()) return listarCanciones();

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""
                    select c from Cancion c
                    join fetch c.album al
                    join fetch al.artista
                    join fetch al.genero
                    where lower(c.titulo) like :patron""", Cancion.class)
                    .setParameter("patron", "%" + texto.toLowerCase() + "%")
                    .getResultList();
        }
    }

    //endregion

    // ---------- Ejercicio 4: listas de reproducción (M:N con datos adicionales) ----------

    @Override
    public void altaLista(ListaReproduccion lista) {
        throw new UnsupportedOperationException("TODO: implementar (unidad 4, ejercicio 4)");
    }

    @Override
    public void anyadirCancionALista(int idLista, int idCancion, int posicion) {
        // Crea un ListaCancion(lista, cancion, posicion) y persístelo.
        throw new UnsupportedOperationException("TODO: implementar (unidad 4, ejercicio 4)");
    }

    @Override
    public List<Cancion> cancionesDeLista(int idLista) {
        // Consulta las ListaCancion de esa lista ordenadas por "posicion" y extrae la canción de cada una.
        throw new UnsupportedOperationException("TODO: implementar (unidad 4, ejercicio 4)");
    }

    // ---------- Ejercicio 5: operación transaccional ----------

    /**
     * Elimina la relación (idCancion, idListaOrigen) y crea (idCancion, idListaDestino,
     * nuevaPosicion) dentro de una única transacción: si el segundo paso falla, el
     * primero también debe deshacerse.
     */
    public void moverCancionDeLista(int idCancion, int idListaOrigen, int idListaDestino, int nuevaPosicion) {
        throw new UnsupportedOperationException("TODO: implementar (unidad 4, ejercicio 5)");
    }

    //region ---------- Resto de la interfaz ----------

    @Override
    public List<Genero> listarGeneros() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select g from Genero g",
                    Genero.class
            ).getResultList();
        }
    }

    @Override
    public List<Artista> listarArtistas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select ar from Artista ar",
                    Artista.class
            ).getResultList();
        }
    }

    @Override
    public List<Album> listarAlbumes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""
                    select al from Album al
                        join fetch al.artista
                        join fetch al.genero
                    """,
                    Album.class
            ).getResultList();
        }
    }

    @Override
    public List<Cancion> listarCanciones() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("""
                    select c from Cancion c
                        join fetch c.album al
                        join fetch al.artista
                        join fetch al.genero
                    """,
                    Cancion.class
            ).getResultList();
        }
    }

    @Override
    public List<ListaReproduccion> listarListas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select l from ListaReproduccion l",
                    ListaReproduccion.class
            ).getResultList();
        }
    }

    //endregion
}
