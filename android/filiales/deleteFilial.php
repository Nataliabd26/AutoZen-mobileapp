<?php
include '../conexion.php';

// Recuperar el ID de la filial que se desea eliminar
$id_filial = $_GET['id'];

// Consulta SQL para eliminar la filial
$sql = "DELETE FROM Filiales WHERE id = ?";
$stmt = $db->prepare($sql);

// Ejecutar la consulta
$stmt->execute([$id_filial]);

header('Content-Type: application/json');
echo json_encode(["message" => "Filial eliminada correctamente"]);
?>
