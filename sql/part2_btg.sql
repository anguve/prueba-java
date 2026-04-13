-- Parte 2 – BTG (ajustar nombres de tablas/columnas al diagrama del PDF)
-- Clientes con algún producto inscrito tal que toda sucursal que ofrece ese producto
-- es visitada por el cliente (el producto no está disponible en sucursales que el cliente no visita).

USE BTG;

SELECT DISTINCT c.nombre
FROM Clientes c
JOIN Inscripciones i ON i.cliente_id = c.id
WHERE EXISTS (
        SELECT 1
        FROM Sucursal_Producto sp
        WHERE sp.producto_id = i.producto_id
    )
  AND NOT EXISTS (
        SELECT 1
        FROM Sucursal_Producto sp
        WHERE sp.producto_id = i.producto_id
          AND NOT EXISTS (
              SELECT 1
              FROM Visitas v
              WHERE v.cliente_id = c.id
                AND v.sucursal_id = sp.sucursal_id
          )
    );
