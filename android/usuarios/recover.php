<?php

ini_set('display_errors', 1);
ini_set('display_startup_errors', 1);
error_reporting(E_ALL);

if (isset($_GET['email'])) {
    try {
        require_once '../conexion.php';

        $email = $_GET['email'];
        $select = "SELECT nombre, apellidos, email FROM Usuarios WHERE email = ?";
        $stmt = $db->prepare($select);
        $stmt->execute([$email]);

        if ($columna = $stmt->fetch(PDO::FETCH_ASSOC)) {
            require_once("../correo/correo.php");

            $cuerpo =
                "Si desea restablecer la contraseña del usuario {$columna['nombre']} {$columna['apellidos']},
                pulse en el siguiente enlace: <a href='https://autozen.es/archivosComunes/restablecerPassword.php?usuario=" . password_hash($email, PASSWORD_DEFAULT) . "'>Restablecer contraseña</a>";

            // Enviar correo
            enviarcorreo($email, "Restablecer clave", $cuerpo);

            // Devolver respuesta clara
            http_response_code(200); // OK
            echo "Email enviado";
        } else {
            http_response_code(404); // Not found
            echo "Correo no encontrado";
        }
    } catch (PDOException $e) {
        http_response_code(500);
        echo "Error en la base de datos: " . $e->getMessage();
    }
} else {
    http_response_code(400);
    echo "Falta parámetro email";
}
?>
