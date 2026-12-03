<?php
/*
Mostrar errores en entorno de desarrollo (quitar en producción)
*/
ini_set('display_errors', 1);
error_reporting(E_ALL);

session_start(); // Necesario para acceder a variables de sesión

include '../conexion.php';
header('Content-Type: application/json');

/*
1. Validar acceso desde sesión o parámetro explícito
*/
// Si no hay sesión activa, pero se envía 'rol_solicitante' por POST, lo usamos
if (!isset($_SESSION['rol']) && isset($_POST['rol_solicitante'])) {
    $_SESSION['rol'] = $_POST['rol_solicitante'];
}

// Extraer rol del solicitante (desde sesión o parámetro)
$rolSolicitante = $_SESSION['rol'] ?? null;

// Validar que sea administrador
if ($rolSolicitante !== 'administrador') {
    echo json_encode([
        "success" => false,
        "message" => "Acceso denegado. Solo administradores pueden agregar trabajadores."
    ]);
    exit;
}

/*
2. Recoger datos del nuevo trabajador
*/
$nombre     = isset($_POST['nombre']) ? trim($_POST['nombre']) : '';
$apellidos  = isset($_POST['apellidos']) ? trim($_POST['apellidos']) : '';
$email      = isset($_POST['email']) ? trim($_POST['email']) : '';
$password   = isset($_POST['password']) ? $_POST['password'] : '';
$dni        = isset($_POST['dni']) ? trim($_POST['dni']) : null;
$rolNuevo   = isset($_POST['rol']) ? trim($_POST['rol']) : '';
$idFilial   = isset($_POST['id_filial']) && $_POST['id_filial'] !== '' ? intval($_POST['id_filial']) : null;

/*
3. Validaciones básicas
*/
$rolesPermitidos = ['administrador', 'administrador_filial', 'asesor'];

if (!$nombre || !$apellidos || !$email || !$password || !in_array($rolNuevo, $rolesPermitidos, true)) {
    echo json_encode(["success" => false, "message" => "Datos inválidos o incompletos."]);
    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode(["success" => false, "message" => "Formato de email inválido."]);
    exit;
}

// Validar que la filial exista (si se ha enviado)
if ($idFilial !== null) {
    $stmtCheck = $db->prepare("SELECT ID FROM Filiales WHERE ID = ?");
    $stmtCheck->execute([$idFilial]);
    if ($stmtCheck->rowCount() === 0) {
        echo json_encode(["success" => false, "message" => "La filial especificada no existe."]);
        exit;
    }
}

try {
    /*
    4. Insertar en BD
    */
    $hash = password_hash($password, PASSWORD_BCRYPT);

    $sql = "INSERT INTO Trabajadores (Nombre, Apellidos, Email, Password, DNI, Rol, ID_filial)
            VALUES (?, ?, ?, ?, ?, ?, ?)";

    $stmt = $db->prepare($sql);
    $stmt->execute([
        $nombre,
        $apellidos,
        $email,
        $hash,
        $dni,
        $rolNuevo,
        $idFilial
    ]);

    // Verificar que se insertó correctamente
    if ($stmt->rowCount() === 1) {
        echo json_encode([
            "success" => true,
            "message" => "Trabajador agregado correctamente",
            "worker_id" => $db->lastInsertId()
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "No se pudo insertar el trabajador en la base de datos."
        ]);
    }

} catch (PDOException $e) {
    if ($e->getCode() == 23000) {
        echo json_encode(["success" => false, "message" => "El email ya está registrado"]);
    } else {
        echo json_encode(["success" => false, "message" => "Error al agregar trabajador: " . $e->getMessage()]);
    }
}
