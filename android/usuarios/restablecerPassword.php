<?php
if (isset($_GET['usuario'])) {
    $token = $_GET['usuario'];
} else {
    die("Token inválido");
}
?>

<!DOCTYPE html>
<html>
<head>
    <title>Restablecer Contraseña</title>
</head>
<body>
    <h2>Restablecer Contraseña</h2>
    <form method="POST" action="procesarRestablecimiento.php">
        <input type="hidden" name="token" value="<?php echo htmlspecialchars($token); ?>">
        <label>Nueva contraseña:</label><br>
        <input type="password" name="new_password" required><br><br>
        <input type="submit" value="Actualizar contraseña">
    </form>
</body>
</html>
