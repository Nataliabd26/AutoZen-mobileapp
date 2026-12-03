<?php
$db = include '../conexion.php';

error_reporting(E_ALL);
ini_set('display_errors', 1);

// Verifica si se recibió UsuarioID
if (isset($_POST['UsuarioID'])) {
    $usuarioID = $_POST['UsuarioID'];

    try {
        $query = "
    SELECT r.ID,
           r.UsuarioID AS UsuarioID,
           r.FechaInicio, r.HoraInicio, r.FechaFin, r.HoraFin,
           r.VehiculoID,
           CONCAT(v.Marca, ' ', v.Modelo) AS MarcaModelo,
           CONCAT('http://10.0.2.2/AutoZen/vehicles_images/', v.imagenRuta) AS ImagenUrl
    FROM reservas r
    INNER JOIN vehiculos v ON r.VehiculoID = v.ID
    WHERE r.UsuarioID = :usuarioID
";

        $stmt = $db->prepare($query);
        $stmt->bindParam(':usuarioID', $usuarioID, PDO::PARAM_INT);
        $stmt->execute();

        $reservas = $stmt->fetchAll(PDO::FETCH_ASSOC);

        header('Content-Type: application/json');
        echo json_encode($reservas);

    } catch (PDOException $e) {
        echo json_encode(["error" => "Error al obtener reservas: " . $e->getMessage()]);
    }

} else {
    echo json_encode(["error" => "UsuarioID no proporcionado"]);
}
?>
