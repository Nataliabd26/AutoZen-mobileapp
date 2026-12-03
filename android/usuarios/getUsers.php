<?php
// Incluir la conexión a la base de datos
include '../conexion.php';

try {
    // Consulta SQL para obtener todos los usuarios
    $sql = "SELECT * FROM Usuarios";
    $stmt = $db->prepare($sql);
    $stmt->execute();

    // Recuperar todos los usuarios en formato de array asociativo
    $usuarios = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // Establecer el encabezado como JSON
    header('Content-Type: application/json');

    // Convertir el array de usuarios a formato JSON y enviarlo
    echo json_encode($usuarios);
} catch (PDOException $e) {
    // En caso de error, devolver un mensaje de error
    echo json_encode(["error" => "Error: " . $e->getMessage()]);
}
?>
