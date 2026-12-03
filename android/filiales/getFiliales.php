<?php
header('Content-Type: application/json; charset=utf-8');
include '../conexion.php';

try {
    // Seleccionamos todos los campos relevantes de la tabla
    $sql = "SELECT 
                ID, 
                Nombre, 
                Direccion, 
                Ciudad, 
                Encargado, 
                Telefono, 
                Email, 
                FechaCreacion
            FROM Filiales
            ORDER BY Nombre ASC";
    $stmt = $db->prepare($sql);
    $stmt->execute();

    $filiales = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "success"  => true,
        "filiales" => $filiales
    ]);

} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error al obtener filiales."
    ]);
}
