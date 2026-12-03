<?php
// Conexión a la base de datos
include '../conexion.php';

// Nueva contraseña en texto plano
$new_password_plain = "1234";

// Hashear la contraseña
$new_password_hashed = password_hash($new_password_plain, PASSWORD_BCRYPT);

// Actualizar contraseñas en la tabla Usuarios
$sql_update_usuarios = "UPDATE Usuarios SET Password = ?";
$stmt_usuarios = $db->prepare($sql_update_usuarios);
$stmt_usuarios->execute([$new_password_hashed]);
echo "Contraseñas de la tabla Usuarios actualizadas correctamente.<br>";

// Actualizar contraseñas en la tabla Trabajadores
$sql_update_trabajadores = "UPDATE Trabajadores SET Password = ?";
$stmt_trabajadores = $db->prepare($sql_update_trabajadores);
$stmt_trabajadores->execute([$new_password_hashed]);
echo "Contraseñas de la tabla Trabajadores actualizadas correctamente.<br>";

echo "<br>¡Proceso completado!";
?>
