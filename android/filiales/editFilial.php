<?php
include '../conexion.php';

// Recuperar los parámetros de la filial que se desea modificar
$id_filial = $_POST['id'];
$nombre = $_POST['nombre'];
$direccion = $_POST['direccion'];
$ciudad = $_POST['ciudad'];
$telefono = $_POST['telefono'];

// Consulta SQL para actualizar los datos de la filial
$sql = "UPDATE Filiales 
        SET nombre = ?, direccion = ?, ciudad = ?, telefono = ? 
        WHERE id = ?";

// Preparar la consulta
$stmt = $db->prepare($sql);

// Ejecutar la consulta con los nuevos valores
$stmt->execute([$nombre, $direccion, $ciudad, $telefono, $id_filial]);

header('Content-Type: application/json');
echo json_encode(["message" => "Filial actualizada correctamente"]);
?>
