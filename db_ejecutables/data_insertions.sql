\c sonoteca
\encoding UTF8

-- Opcional: descomenta si quieres limpiar antes de volver a insertar
TRUNCATE generos, artistas, albumes, canciones, listas_reproduccion, lista_cancion RESTART IDENTITY CASCADE;

-- 1. Géneros (ids 1..5)
INSERT INTO generos (nombre) VALUES
    ('Rock'),
    ('Pop'),
    ('Jazz'),
    ('Electrónica'),
    ('Indie');

-- 2. Artistas (ids 1..6; los ids 5 y 6 no tienen álbumes para probar artistasSinAlbumes())
INSERT INTO artistas (nombre, nacionalidad) VALUES
    ('Queen', 'Reino Unido'),
    ('Daft Punk', 'Francia'),
    ('Rosalía', 'España'),
    ('Miles Davis', 'Estados Unidos'),
    ('Vetusta Morla', 'España'),
    ('Adele', 'Reino Unido');

-- 3. Álbumes (ids 1..6)
INSERT INTO albumes (titulo, anio, artista_id, genero_id) VALUES
    ('The Works', 1984, 1, 1),                -- id 1: Queen - Rock
    ('A Night at the Opera', 1975, 1, 1),     -- id 2: Queen - Rock (segundo álbum del mismo artista)
    ('Random Access Memories', 2013, 2, 4),   -- id 3: Daft Punk - Electrónica
    ('Discovery', 2001, 2, 4),                -- id 4: Daft Punk - Electrónica
    ('Motomami', 2022, 3, 2),                 -- id 5: Rosalía - Pop
    ('Kind of Blue', 1959, 4, 3);             -- id 6: Miles Davis - Jazz

-- 4. Canciones (ids 1..15)
INSERT INTO canciones (titulo, duracion_segundos, numero_pista, album_id) VALUES
    -- Álbum 1: The Works (Queen)
    ('Radio Ga Ga', 348, 1, 1),
    ('Tear It Up', 208, 2, 1),
    ('It''s a Hard Life', 248, 3, 1),
    ('Hammer to Fall', 268, 6, 1),

    -- Álbum 2: A Night at the Opera (Queen)
    ('Love of My Life', 218, 9, 2),
    ('Bohemian Rhapsody', 354, 11, 2),

    -- Álbum 3: Random Access Memories (Daft Punk)
    ('Give Life Back to Music', 274, 1, 3),
    ('Instant Crush', 337, 5, 3),
    ('Get Lucky', 369, 8, 3),

    -- Álbum 4: Discovery (Daft Punk)
    ('One More Time', 320, 1, 4),
    ('Harder, Better, Faster, Stronger', 224, 4, 4),

    -- Álbum 5: Motomami (Rosalía)
    ('Saoko', 137, 1, 5),
    ('Candy', 193, 2, 5),

    -- Álbum 6: Kind of Blue (Miles Davis)
    ('So What', 562, 1, 6),
    ('Blue in Green', 337, 3, 6);

-- 5. Listas de reproducción (ids 1..3)
INSERT INTO listas_reproduccion (nombre) VALUES
    ('Favoritas'),
    ('Entrenamiento'),
    ('Chill & Estudio');

-- 6. Relaciones lista_cancion (con posiciones desordenadas a propósito para verificar el ORDER BY posicion)
INSERT INTO lista_cancion (lista_id, cancion_id, posicion) VALUES
    -- Lista 1 (Favoritas)
    (1, 6, 2),   -- Bohemian Rhapsody en pos 2
    (1, 1, 1),   -- Radio Ga Ga en pos 1
    (1, 9, 3),   -- Get Lucky en pos 3
    (1, 12, 4),  -- Saoko en pos 4

    -- Lista 2 (Entrenamiento)
    (2, 11, 1),  -- Harder, Better, Faster, Stronger en pos 1
    (2, 10, 2),  -- One More Time en pos 2
    (2, 4, 3),   -- Hammer to Fall en pos 3

    -- Lista 3 (Chill & Estudio)
    (3, 14, 1),  -- So What en pos 1
    (3, 15, 2),  -- Blue in Green en pos 2
    (3, 5, 3);   -- Love of My Life en pos 3