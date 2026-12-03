<?php
header('Content-Type: application/json; charset=utf-8');
$db = include '../conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Método no permitido"]);
    exit;
}

$id          = isset($_POST['id']) ? intval($_POST['id']) : 0;
$marca       = $_POST['marca'] ?? '';
$modelo      = $_POST['modelo'] ?? '';
$ano         = $_POST['ano'] ?? '';
$kilometros  = $_POST['kilometros'] ?? '';
$precio      = $_POST['precio'] ?? '';
$ciudad      = $_POST['ciudad'] ?? '';
$plazas      = $_POST['plazas'] ?? '';
$transmision = $_POST['transmision'] ?? '';
$rol         = $_POST['rol_solicitante'] ?? '';
$idFilialSolicitante = isset($_POST['id_filial_solicitante']) ? (int) $_POST['id_filial_solicitante'] : 0;

if ($id <= 0 || $marca === '' || $modelo === '' || $ciudad === '' || $transmision === '') {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Faltan campos obligatorios o ID inválido"]);
    exit;
}

try {
    // Verificar si el vehículo existe
    $stmtCheck = $db->prepare("SELECT Ciudad, imagenRuta FROM Vehiculos WHERE ID = ?");
    $stmtCheck->execute([$id]);
    $vehiculo = $stmtCheck->fetch(PDO::FETCH_ASSOC);

    if (!$vehiculo) {
        http_response_code(404);
        echo json_encode(["success" => false, "message" => "Vehículo no encontrado"]);
        exit;
    }

    // Validar permisos
    if ($rol === 'administrador_filial') {
        $stmtF = $db->prepare("SELECT Ciudad FROM Filiales WHERE ID = ?");
        $stmtF->execute([$idFilialSolicitante]);
        $filial = $stmtF->fetch(PDO::FETCH_ASSOC);

        if (!$filial || $filial['Ciudad'] !== $vehiculo['Ciudad']) {
            http_response_code(403);
            echo json_encode(["success" => false, "message" => "No puedes editar vehículos de otra filial"]);
            exit;
        }
    } elseif ($rol !== 'administrador') {
        http_response_code(403);
        echo json_encode(["success" => false, "message" => "Rol no autorizado"]);
        exit;
    }

    // Manejo de imagen (opcional)
    $imagenRuta = $vehiculo['imagenRuta']; // Mantener la actual por defecto
    if (isset($_FILES['imagen']) && $_FILES['imagen']['error'] === UPLOAD_ERR_OK) {
        // Validar tipo y tamaño
        $allowedTypes = ['image/jpeg', 'image/png', 'image/webp'];
        $fileType = mime_content_type($_FILES['imagen']['tmp_name']);
        if (!in_array($fileType, $allowedTypes)) {
            echo json_encode(["success" => false, "message" => "Formato de imagen no permitido"]);
            exit;
        }
        if ($_FILES['imagen']['size'] > 2 * 1024 * 1024) {
            echo json_encode(["success" => false, "message" => "La imagen supera el tamaño máximo de 2MB"]);
            exit;
        }

        // Subir nueva imagen
        $nombreArchivo = time() . "_" . basename($_FILES['imagen']['name']);
        $rutaDestino = __DIR__ . "/../../vehicles_images/" . $nombreArchivo;

        if (move_uploaded_file($_FILES['imagen']['tmp_name'], $rutaDestino)) {
            // Borrar imagen anterior si existe
            if (!empty($vehiculo['imagenRuta'])) {
                $rutaAnterior = __DIR__ . "/../../vehicles_images/" . $vehiculo['imagenRuta'];
                if (is_file($rutaAnterior)) {
                    @unlink($rutaAnterior);
                }
            }
            $imagenRuta = $nombreArchivo;
        } else {
            echo json_encode(["success" => false, "message" => "Error al subir la imagen"]);
            exit;
        }
    }

    // Actualizar datos
    $sql = "UPDATE Vehiculos 
            SET Marca = ?, Modelo = ?, Ano = ?, Kilometros = ?, Precio = ?, Ciudad = ?, Plazas = ?, Transmision = ?, imagenRuta = ?
            WHERE ID = ?";
    $stmt = $db->prepare($sql);
    $stmt->execute([$marca, $modelo, $ano, $kilometros, $precio, $ciudad, $plazas, $transmision, $imagenRuta, $id]);

    echo json_encode(["success" => true, "message" => "Vehículo actualizado correctamente"]);

} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["success" => false, "message" => "Error: " . $e->getMessage()]);
}
