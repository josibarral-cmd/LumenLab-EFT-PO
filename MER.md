# Modelo entidad-relación de LumenLab (práctica)

```text
ORGANIZACION [1] ─────────────── [N] ORDEN
id (PK)                          codigo (PK)
nombre                           id_organizacion (FK → organizacion.id)
contacto                         tipo
                                 descripcion
                                 estado
                                 gramos, horas (solo IMPRESION_3D)
                                 centimetros, espesor (solo CORTE_LASER)
```

**Normalización.** La organización no se duplica dentro de cada orden: la orden conserva su `id_organizacion` como clave foránea. El código único es clave primaria. Los atributos específicos quedan en columnas opcionales según el tipo. Para un caso más amplio podría usarse una tabla por subtipo, pero este modelo es deliberadamente pequeño para aprender la relación 1:N y JDBC.

**Regla de R1.** La transición entre estados se valida en `OrdenRepository`. El `CHECK` SQL solo restringe los valores permitidos; no reemplaza la validación de transición.
