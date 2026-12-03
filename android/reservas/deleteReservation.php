<?php
$db = include '../conexion.php';

header('Content-Type: application/json'); // Asegura que la respuesta sea JSON

if (isset($_GET['id'])) {
    $id = $_GET['id'];

    try {
        $query = "DELETE FROM reservas WHERE ID = :id";
        $stmt = $db->prepare($query);
        $stmt->bindParam(':id', $id, PDO::PARAM_INT);
        $stmt->execute();

        echo json_encode(["success" => true]); // Respuesta esperada por Android
    } catch (PDOException $e) {
        echo json_encode(["error" => "Error al eliminar la reserva: " . $e->getMessage()]);
    }
} else {
    echo json_encode(["error" => "ID no proporcionado"]); // Evita texto plano
}
?>
