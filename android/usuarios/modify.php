<?php
include '../conexion.php';

// Recuperamos los parámetros pasados por la URL
$email = $_GET['email'];
$telefono = $_GET['telefono'];  
$nombre = $_GET['nombre'];
$apellidos = $_GET['apellidos'];
$password = $_GET['clave'];  // La nueva contraseña (en caso de que se quiera modificar)

$email2 = $_GET['email2'];
$telefono2 = $_GET['telefono2'];  // Nuevo teléfono

// Verificamos si los campos no han cambiado, de ser así, los dejamos en null para no compararlos
if ($email === $email2) {
    $email3 = null;
} else {
    $email3 = $email2;
}

if ($telefono === $telefono2) {
    $telefono3 = null;
} else {
    $telefono3 = $telefono2;
}

// Consultamos si ya existe un usuario con el mismo teléfono o email
$sql = "SELECT * FROM Usuarios WHERE email = ? OR telefono = ?";
$consulta = $db->prepare($sql);
$consulta->execute([$email3, $telefono3]);

// Si no hay registros duplicados, continuamos con la modificación
if ($consulta->rowCount() == 0) {
    // Ahora buscamos al usuario que queremos modificar
    $sql = "SELECT * FROM Usuarios WHERE email = ?";
    $consulta = $db->prepare($sql);
    $consulta->execute([$email]);

    // Si el usuario existe, verificamos la contraseña
    if ($consulta->rowCount() > 0) {
        $us = $consulta->fetch();

        // Si la contraseña proporcionada no coincide con la almacenada, la actualizamos
        if (!password_verify($password, $us['clave'])) {
            $password = password_hash($password, PASSWORD_DEFAULT);  // Si la contraseña es incorrecta, la ciframos
        }

        // Actualizamos los datos del usuario
        $sql = "UPDATE Usuarios 
                SET telefono = ?, nombre = ?, apellidos = ?, email = ?, clave = ? 
                WHERE email = ?";
        
        // Preparamos y ejecutamos la consulta para actualizar la información
        $consulta = $db->prepare($sql);
        $consulta->execute([$telefono2, $nombre, $apellidos, $email2, $password, $email]);

        $respuesta = 1;  // Respuesta exitosa
    }
} else {
    $respuesta = 0;  // Respuesta indicando que ya existe un usuario con el teléfono o email
}

// Establecemos que la respuesta será en formato JSON
header('Content-Type: application/json');
echo json_encode($respuesta);
?>
