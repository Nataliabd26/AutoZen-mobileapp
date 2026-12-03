<?php
header('Content-Type: application/json; charset=utf-8');
$db = include '../conexion.php';

try {
    
    $idFilial = null;
    if (isset($_REQUEST['id_filial']) && is_numeric($_REQUEST['id_filial'])) {
        $idFilial = (int) $_REQUEST['id_filial'];
    }

    $baseImgUrl = "http://10.0.2.2/AutoZen/vehicles_images/";

    if ($idFilial) {
        // Obtener ciudad de la filial
        $sqlCity = "SELECT Ciudad FROM Filiales WHERE ID = :id";
        $stmtC = $db->prepare($sqlCity);
        $stmtC->bindParam(':id', $idFilial, PDO::PARAM_INT);
        $stmtC->execute();
        $filial = $stmtC->fetch(PDO::FETCH_ASSOC);

        if (!$filial) {
            echo json_encode([
                "success" => false,
                "message" => "Filial no encontrada"
            ]);
            exit;
        }

        // Filtrar vehículos por ciudad de la filial
        $sql = "SELECT * FROM Vehiculos WHERE Ciudad = :ciudad ORDER BY Marca, Modelo, ID DESC";
        $stmt = $db->prepare($sql);
        $stmt->bindParam(':ciudad', $filial['Ciudad'], PDO::PARAM_STR);
        $stmt->execute();
        $vehiculos = $stmt->fetchAll(PDO::FETCH_ASSOC);
    } else {
        // Sin filtro: todos (p.ej., para administrador)
        $sql = "SELECT * FROM Vehiculos ORDER BY Marca, Modelo, ID DESC";
        $stmt = $db->prepare($sql);
        $stmt->execute();
        $vehiculos = $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    foreach ($vehiculos as &$v) {
        $v['imagenRuta'] = !empty($v['imagenRuta'])
            ? $baseImgUrl . $v['imagenRuta']
            : $baseImgUrl . "car.png";
    }

    echo json_encode([
        "success" => true,
        "count" => count($vehiculos),
        "vehiculos" => $vehiculos
    ]);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Error en el servidor: " . $e->getMessage()
    ]);
}
