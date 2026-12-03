<?php
// Incluimos la conexión PDO
include '../conexion.php';
header('Content-Type: application/json');

// Leemos los datos enviados desde la app
$data = json_decode(file_get_contents("php://input"));

if (!isset($data->UsuarioID) || !isset($data->VehiculoID)) {
    echo json_encode(["success" => false, "message" => "Parámetros incompletos."]);
    exit;
}

$usuarioID = intval($data->UsuarioID);
$vehiculoID = intval($data->VehiculoID);

try {
    // Eliminamos el favorito usando condiciones seguras
    $sql = "DELETE FROM Favoritos WHERE UsuarioID = ? AND VehiculoID = ?";
    $stmt = $db->prepare($sql);
    $stmt->execute([$usuarioID, $vehiculoID]);

    echo json_encode(["success" => true, "message" => "Favorito eliminado correctamente."]);

} catch (PDOException $e) {
    echo json_encode(["success" => false, "message" => "Error al eliminar favorito: " . $e->getMessage()]);
}
?>
