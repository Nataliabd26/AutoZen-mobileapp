<?php
/*
Actualiza un trabajador. Solo un administrador puede modificar.
 - Campos editables: nombre, apellidos, email, dni, password (opcional)
 - Campos opcionales: rol, id_filial (si no se envían, se conservan)
 - La contraseña solo se actualiza si se envía una nueva (no bullets “••••”)
 - Respuestas en JSON con success/message
*/

ini_set('display_errors', 1);
error_reporting(E_ALL);

session_start(); // Activar sesión si se usa

header('Content-Type: application/json');
include '../conexion.php';

/*
Helpers para leer parámetros tanto de POST como de GET
*/
function param($k, $default = null) {
    return $_POST[$k] ?? $_GET[$k] ?? $default;
}
function has_param($k) {
    return array_key_exists($k, $_POST) || array_key_exists($k, $_GET);
}

/*
1. Validar acceso desde sesión o parámetro explícito
*/
// Si no hay sesión activa, pero se envía 'rol_solicitante', lo usamos
if (!isset($_SESSION['rol']) && isset($_POST['rol_solicitante'])) {
    $_SESSION['rol'] = $_POST['rol_solicitante'];
}

// Extraer rol del solicitante
$rolSolicitante = $_SESSION['rol'] ?? null;

// Solo el administrador puede actualizar trabajadores
if ($rolSolicitante !== 'administrador') {
    echo json_encode([
        "success" => false,
        "message" => "Acceso denegado. Tu rol no permite editar trabajadores."
    ]);
    exit;
}

/*
2. Recoger datos del trabajador a actualizar
*/
$id        = (int) param('id', 0);
$nombre    = trim((string) param('nombre', ''));
$apellidos = trim((string) param('apellidos', ''));
$email     = trim((string) param('email', ''));
$dniRaw    = param('dni', null);
$dni       = $dniRaw !== null ? trim((string) $dniRaw) : null;

// Opcionales que, si no se envían, se conservan
$rolNuevo        = has_param('rol') ? trim((string) param('rol', '')) : null;
$idFilialRaw     = has_param('id_filial') ? param('id_filial', null) : null; // puede ser "", null o numérico
$passwordIn      = param('password', ''); // si vacío/no enviado/no cambiado → no se actualiza

/*
3. Validaciones básicas
*/
if ($id <= 0 || $nombre === '' || $apellidos === '' || $email === '') {
    echo json_encode(["success" => false, "message" => "Datos inválidos o incompletos."]);
    exit;
}

$rolesPermitidos = ['administrador', 'administrador_filial', 'asesor'];
if ($rolNuevo !== null && $rolNuevo !== '' && !in_array($rolNuevo, $rolesPermitidos, true)) {
    echo json_encode(["success" => false, "message" => "Rol inválido."]);
    exit;
}

try {
    /*
    4. Obtener registro actual
    */
    $sqlSel = "SELECT ID, Email, Password AS password_hash, Rol, ID_filial FROM Trabajadores WHERE ID = :id LIMIT 1";
    $stSel  = $db->prepare($sqlSel);
    $stSel->bindValue(':id', $id, PDO::PARAM_INT);
    $stSel->execute();
    $actual = $stSel->fetch(PDO::FETCH_ASSOC);

    if (!$actual) {
        echo json_encode(["success" => false, "message" => "Trabajador no encontrado."]);
        exit;
    }

    /*
    5. Comprobar duplicado de Email
    */
    $sqlDup = "SELECT 1 FROM Trabajadores WHERE Email = :email AND ID <> :id LIMIT 1";
    $stDup  = $db->prepare($sqlDup);
    $stDup->execute([':email' => $email, ':id' => $id]);
    if ($stDup->fetch()) {
        echo json_encode(["success" => false, "message" => "El email ya está registrado por otro trabajador."]);
        exit;
    }

    /*
    6. Validar filial si se pretende cambiar
    */
    $cambiaFilial = has_param('id_filial');
    $idFilial = null;
    $setIDFilial = false;
    if ($cambiaFilial) {
        if ($idFilialRaw === '' || $idFilialRaw === null) {
            $setIDFilial = true;
            $idFilial = null;
        } else {
            $idFilial = (int) $idFilialRaw;
            $stFil = $db->prepare("SELECT 1 FROM Filiales WHERE ID = :idf LIMIT 1");
            $stFil->bindValue(':idf', $idFilial, PDO::PARAM_INT);
            $stFil->execute();
            if (!$stFil->fetch()) {
                echo json_encode(["success" => false, "message" => "La filial indicada no existe."]);
                exit;
            }
            $setIDFilial = true;
        }
    }

    /*
    7. Construir UPDATE dinámico
    */
    $set = [
        "Nombre = :nombre",
        "Apellidos = :apellidos",
        "Email = :email",
        "DNI = :dni"
    ];
    $params = [
        ':nombre'    => $nombre,
        ':apellidos' => $apellidos,
        ':email'     => $email,
        ':dni'       => ($dni !== null && $dni !== '') ? $dni : null,
        ':id'        => $id
    ];

    if ($rolNuevo !== null && $rolNuevo !== '') {
        $set[] = "Rol = :rol";
        $params[':rol'] = $rolNuevo;
    }

    if ($setIDFilial) {
        $set[] = "ID_filial = :id_filial";
    }

    $updatePassword = false;
    if ($passwordIn !== '' && mb_strpos($passwordIn, '•') === false) {
        if (!password_verify($passwordIn, $actual['password_hash'])) {
            $params[':password'] = password_hash($passwordIn, PASSWORD_BCRYPT);
            $set[] = "Password = :password";
            $updatePassword = true;
        }
    }

    $sql = "UPDATE Trabajadores SET " . implode(", ", $set) . " WHERE ID = :id";
    $stUp = $db->prepare($sql);

    // Binds obligatorios
    $stUp->bindValue(':nombre', $params[':nombre'], PDO::PARAM_STR);
    $stUp->bindValue(':apellidos', $params[':apellidos'], PDO::PARAM_STR);
    $stUp->bindValue(':email', $params[':email'], PDO::PARAM_STR);
    if ($params[':dni'] === null) {
        $stUp->bindValue(':dni', null, PDO::PARAM_NULL);
    } else {
        $stUp->bindValue(':dni', $params[':dni'], PDO::PARAM_STR);
    }
    $stUp->bindValue(':id', $params[':id'], PDO::PARAM_INT);

    // Binds opcionales
    if (isset($params[':rol'])) {
        $stUp->bindValue(':rol', $params[':rol'], PDO::PARAM_STR);
    }
    if ($setIDFilial) {
        if ($idFilial === null) {
            $stUp->bindValue(':id_filial', null, PDO::PARAM_NULL);
        } else {
            $stUp->bindValue(':id_filial', $idFilial, PDO::PARAM_INT);
        }
    }
    if ($updatePassword) {
        $stUp->bindValue(':password', $params[':password'], PDO::PARAM_STR);
    }

    $ok = $stUp->execute();

    echo json_encode([
        "success" => (bool) $ok,
        "message" => $ok ? "Trabajador actualizado correctamente." : "No se pudo actualizar el trabajador."
    ]);

} catch (PDOException $e) {
    if ($e->getCode() === '23000') {
        echo json_encode(["success" => false, "message" => "Violación de restricción: email ya existente."]);
    } else {
        echo json_encode(["success" => false, "message" => "Error: " . $e->getMessage()]);
    }
}
