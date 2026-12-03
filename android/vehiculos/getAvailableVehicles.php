<?php
$conn = include '../conexion.php';
error_reporting(E_ALL);
ini_set('display_errors', 1);

if (isset($_POST['FechaInicio']) && isset($_POST['FechaFin'])) {
    $fechaInicio = $_POST['FechaInicio'];
    $fechaFin = $_POST['FechaFin'];

    try {
        // Selecciona vehículos que NO estén reservados en ese rango
        $query = "
            SELECT v.*
            FROM vehiculos v
            WHERE v.ID NOT IN (
                SELECT VehiculoID
                FROM reservas
                WHERE (FechaInicio <= :fechaFin AND FechaFin >= :fechaInicio)
            )
        ";

        $stmt = $conn->prepare($query);
        $stmt->bindParam(':fechaInicio', $fechaInicio);
        $stmt->bindParam(':fechaFin', $fechaFin);
        $stmt->execute();

        $vehiculos = $stmt->fetchAll(PDO::FETCH_ASSOC);

        // Añadir imagen completa si es necesario
        foreach ($vehiculos as &$v) {
            $v['imagenRuta'] = 'http://10.0.2.2/AutoZen/vehicles_images/' . $v['imagenRuta'];
        }

        echo json_encode($vehiculos);
    } catch (PDOException $e) {
        echo json_encode(["error" => "Error en la base de datos: " . $e->getMessage()]);
    }

} else {
    echo json_encode(["error" => "Fechas no proporcionadas"]);
}
?>
