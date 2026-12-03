<?php
/*
Elimina un trabajador de la base de datos.
Solo un administrador puede realizar esta operación.

 - Requiere: ID del trabajador
 - Respaldo de sesión: si no hay $_SESSION['rol'], se acepta 'rol_solicitante' por POST
 - Respuesta: JSON con success y message
*/

ini_set('display_errors', 1);
error_reporting(E_ALL);

session_start(); // Activar sesión si existe

header('Content-Type: application/json');
include '../conexion.php';

/*
1. Validar acceso desde sesión o parámetro explícito
*/
if (!isset($_SESSION['rol']) && isset($_POST['rol_solicitante'])) {
    $_SESSION['rol'] = $_POST['rol_solicitante'];
}

$rolSolicitante = $_SESSION['rol'] ?? null;

if ($rolSolicitante !== 'administrador') {
    echo json_encode([
        "success" => false,
        "message" => "Acceso denegado. Solo administradores pueden eliminar trabajadores."
    ]);
    exit;
}

/*
2. Recoger ID del trabajador
*/
$id = isset($_POST['id']) ? intval($_POST['id']) : 0;

if ($id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "ID inválido. No se puede eliminar el trabajador."
    ]);
    exit;
}

/*
3. Verificar existencia del trabajador
*/
$stmtCheck = $db->prepare("SELECT ID FROM Trabajadores WHERE ID = ?");
$stmtCheck->execute([$id]);

if ($stmtCheck->rowCount() === 0) {
    echo json_encode([
        "success" => false,
        "message" => "El trabajador no existe o ya fue eliminado."
    ]);
    exit;
}

/*
4. Eliminar trabajador
*/
try {
    $stmtDelete = $db->prepare("DELETE FROM Trabajadores WHERE ID = ?");
    $stmtDelete->execute([$id]);

    echo json_encode([
        "success" => true,
        "message" => "Trabajador eliminado correctamente."
    ]);

} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Error al eliminar trabajador: " . $e->getMessage()
    ]);
}
