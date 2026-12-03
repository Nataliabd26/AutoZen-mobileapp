<?php
// Conexión con la base de datos mediante PDO
$db = include '../conexion.php';
header('Content-Type: application/json');

// Capturamos los datos JSON enviados desde la app
$data = json_decode(file_get_contents("php://input"));

/**
 * Validamos que los parámetros estén presentes
 */
if (!isset($data->UsuarioID) || !isset($data->VehiculoID)) {
    echo json_encode([
        "success" => false,
        "message" => "Parámetros incompletos. Se requiere UsuarioID y VehiculoID."
    ]);
    exit;
}

$usuarioID = intval($data->UsuarioID);
$vehiculoID = intval($data->VehiculoID);

try {
    /**
     * Verificamos si el favorito ya existe para evitar duplicados manualmente.
     * Esto evita depender de errores PDO por claves primarias duplicadas.
     */
    $sqlCheck = "SELECT COUNT(*) FROM Favoritos WHERE UsuarioID = ? AND VehiculoID = ?";
    $checkStmt = $db->prepare($sqlCheck);
    $checkStmt->execute([$usuarioID, $vehiculoID]);

    if ($checkStmt->fetchColumn() > 0) {
        echo json_encode([
            "success" => false,
            "message" => "Este vehículo ya está marcado como favorito."
        ]);
        exit;
    }

    /**
     * Si no existe, insertamos el nuevo favorito de forma segura.
     */
    $sqlInsert = "INSERT INTO Favoritos (UsuarioID, VehiculoID) VALUES (?, ?)";
    $insertStmt = $db->prepare($sqlInsert);
    $insertStmt->execute([$usuarioID, $vehiculoID]);

    echo json_encode([
        "success" => true,
        "message" => "Vehículo añadido a favoritos correctamente."
    ]);

} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error en la base de datos: " . $e->getMessage()
    ]);
}
?>
