<?php
header('Content-Type: application/json; charset=utf-8');

try {
    $db = include '../conexion.php';

    $idFilial = null;
    if (isset($_REQUEST['id_filial']) && is_numeric($_REQUEST['id_filial'])) {
        $idFilial = (int) $_REQUEST['id_filial'];
    }

    if (!$idFilial) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "Parámetro id_filial es obligatorio y debe ser numérico"
        ]);
        exit;
    }

    $sqlFilial = "SELECT ID, Nombre, Ciudad FROM Filiales WHERE ID = :id";
    $stmtF = $db->prepare($sqlFilial);
    $stmtF->bindParam(':id', $idFilial, PDO::PARAM_INT);
    $stmtF->execute();
    $filial = $stmtF->fetch(PDO::FETCH_ASSOC);

    if (!$filial) {
        http_response_code(404);
        echo json_encode([
            "success" => false,
            "message" => "Filial no encontrada"
        ]);
        exit;
    }

    $BASE_IMG_URL = 'http://10.0.2.2/AutoZen/vehicles_images/';

    $sql = "
        SELECT
            r.ID          AS ReservaID,
            r.FechaInicio AS FechaInicio,
            r.HoraInicio  AS HoraInicio,
            r.FechaFin    AS FechaFin,
            r.HoraFin     AS HoraFin,

            v.ID          AS VehiculoID,
            v.Marca       AS Marca,
            v.Modelo      As Modelo,
            v.Ciudad      AS CiudadVehiculo,
            v.imagenRuta  AS ImagenRuta,

            u.ID          AS UsuarioID,
            u.Nombre      AS UsuarioNombre,
            u.Apellidos   AS UsuarioApellidos,
            u.Email       AS UsuarioEmail,
            u.Telefono    AS UsuarioTelefono

        FROM Reservas r
        INNER JOIN Vehiculos v ON r.VehiculoID = v.ID
        INNER JOIN Usuarios  u ON r.UsuarioID  = u.ID
        WHERE v.Ciudad = :ciudad
        ORDER BY r.FechaInicio DESC, r.HoraInicio DESC, r.ID DESC
    ";

    $stmt = $db->prepare($sql);
    $stmt->bindParam(':ciudad', $filial['Ciudad'], PDO::PARAM_STR);
    $stmt->execute();
    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

    $reservas = [];
    foreach ($rows as $row) {
        $reservas[] = [
            "reserva" => [
                "id"           => (int) $row['ReservaID'],
                "fecha_inicio" => $row['FechaInicio'],
                "hora_inicio"  => $row['HoraInicio'],
                "fecha_fin"    => $row['FechaFin'],
                "hora_fin"     => $row['HoraFin']
            ],
            "vehiculo" => [
                "id"        => (int) $row['VehiculoID'],
                "marca"     => $row['Marca'],
                "modelo"    => $row['Modelo'],
                "imagenUrl" => $row['ImagenRuta'] ? ($BASE_IMG_URL . $row['ImagenRuta']) : null
            ],
            "usuario" => [
                "id"         => (int) $row['UsuarioID'],
                "nombre"     => $row['UsuarioNombre'],
                "apellidos"  => $row['UsuarioApellidos'],
                "email"      => $row['UsuarioEmail'],
                "telefono"   => $row['UsuarioTelefono']
            ]
        ];
    }

    echo json_encode([
        "success" => true,
        "message" => "OK",
        "filial"  => [
            "id"     => (int) $filial['ID'],
            "nombre" => $filial['Nombre'],
            "ciudad" => $filial['Ciudad']
        ],
        "count"    => count($reservas),
        "reservas" => $reservas
    ]);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Error en el servidor: " . $e->getMessage()
    ]);
}
