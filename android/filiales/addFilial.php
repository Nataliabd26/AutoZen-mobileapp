<?php
header('Content-Type: application/json; charset=utf-8');
include '../conexion.php';

try {
    // Recuperar parámetros (GET en tu implementación actual)
    $nombre    = isset($_GET['nombre']) ? trim($_GET['nombre']) : '';
    $direccion = isset($_GET['direccion']) ? trim($_GET['direccion']) : '';
    $ciudad    = isset($_GET['ciudad']) ? trim($_GET['ciudad']) : '';
    $telefono  = isset($_GET['telefono']) ? trim($_GET['telefono']) : '';

    // Validaciones mínimas
    if ($nombre === '' || $direccion === '' || $ciudad === '') {
        echo json_encode([
            "success" => false,
            "message" => "Nombre, dirección y ciudad son obligatorios"
        ]);
        exit;
    }

    // Validar teléfono: exactamente 9 dígitos numéricos
    if (!preg_match('/^\d{9}$/', $telefono)) {
        echo json_encode([
            "success" => false,
            "message" => "El teléfono debe tener exactamente 9 dígitos numéricos"
        ]);
        exit;
    }

    // Insertar en la base de datos
    $sql = "INSERT INTO Filiales (Nombre, Direccion, Ciudad, Telefono) 
            VALUES (?, ?, ?, ?)";
    $stmt = $db->prepare($sql);
    $stmt->execute([$nombre, $direccion, $ciudad, $telefono]);

    echo json_encode([
        "success" => true,
        "message" => "Filial añadida correctamente",
        "id"      => $db->lastInsertId()
    ]);

} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error al añadir la filial: " . $e->getMessage()
    ]);
}
