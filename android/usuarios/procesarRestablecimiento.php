<?php
require_once '../conexion.php';

if (isset($_POST['token']) && isset($_POST['new_password'])) {
    $token = $_POST['token'];
    $newPassword = password_hash($_POST['new_password'], PASSWORD_DEFAULT);

    // Buscar el email que coincida con el hash (revisar con todos los emails de la base de datos)
    $sql = "SELECT email FROM Usuarios";
    $consulta = $db->prepare($sql);
    $consulta->execute();
    $usuarios = $consulta->fetchAll(PDO::FETCH_ASSOC);

    $emailEncontrado = null;
    foreach ($usuarios as $usuario) {
        if (password_verify($usuario['email'], $token)) {
            $emailEncontrado = $usuario['email'];
            break;
        }
    }

    if ($emailEncontrado) {
        $sqlUpdate = "UPDATE Usuarios SET password = ? WHERE email = ?";
        $update = $db->prepare($sqlUpdate);
        $update->execute([$newPassword, $emailEncontrado]);
        echo "Contraseña actualizada correctamente.";
    } else {
        echo "Token inválido.";
    }
} else {
    echo "Datos incompletos.";
}
?>
