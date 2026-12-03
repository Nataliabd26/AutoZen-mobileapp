<?php
include '../conexion.php';
header('Content-Type: application/json');

if (!isset($_GET['UsuarioID']) || !is_numeric($_GET['UsuarioID'])) {
    echo json_encode([
        "success" => false,
        "message" => "UsuarioID no proporcionado o inválido."
    ]);
    exit;
}

$usuarioID = intval($_GET['UsuarioID']);

try {
    $sql = "SELECT v.ID, v.Marca, v.Modelo, v.Ano, v.Kilometros, v.Precio, v.Ciudad,
                   v.Plazas, v.Transmision, v.imagenRuta
            FROM Favoritos f
            INNER JOIN Vehiculos v ON f.VehiculoID = v.ID
            WHERE f.UsuarioID = ?";

    $stmt = $db->prepare($sql);
    $stmt->execute([$usuarioID]);

    $vehiculosFavoritos = [];

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $vehiculosFavoritos[] = $row;
    }

    echo json_encode([
        "success" => true,
        "favoritos" => $vehiculosFavoritos
    ], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);

} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error en favoritos: " . $e->getMessage()
    ]);
}
?>
