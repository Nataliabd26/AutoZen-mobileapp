<?php
header('Content-Type: application/json');
include __DIR__ . '/../conexion.php';

$response = ["success" => false, "message" => ""];

// Validación simple: 8 dígitos + 1 letra mayúscula
function validarDNI($dni) {
    return preg_match('/^\d{8}[A-Z]$/', $dni);
}

try {
    $nombre    = $_POST['nombre'] ?? '';
    $apellidos = $_POST['apellidos'] ?? '';
    $email     = $_POST['email'] ?? '';
    $telefono  = $_POST['telefono'] ?? '';
    $dni       = strtoupper($_POST['dni'] ?? '');
    $usuario   = $_POST['usuario'] ?? '';
    $password  = $_POST['password'] ?? '';

    // Validación básica
    if ($nombre === '' || $apellidos === '' || $email === '' || $telefono === '' || $dni === '' || $usuario === '' || $password === '') {
        $response['message'] = "Faltan campos obligatorios.";
        echo json_encode($response);
        exit;
    }

    // Validación de formato de DNI
    if (!validarDNI($dni)) {
        $response['message'] = "DNI con formato incorrecto o existente";
        echo json_encode($response);
        exit;
    }

    // Comprobar duplicados en correo, usuario, teléfono o DNI
    $sqlCheck = "SELECT 1 FROM Usuarios WHERE Email = ? OR Usuario = ? OR Telefono = ? OR DNI = ?";
    $stmtCheck = $db->prepare($sqlCheck);
    $stmtCheck->execute([$email, $usuario, $telefono, $dni]);

    if ($stmtCheck->rowCount() > 0) {
        $response['message'] = "DNI con formato incorrecto o existente";
        echo json_encode($response);
        exit;
    }

    // Hashear contraseña
    $passwordHash = password_hash($password, PASSWORD_BCRYPT);

    // Insertar usuario (nombre y apellidos pueden repetirse)
    $sqlInsert = "INSERT INTO Usuarios (Nombre, Apellidos, Email, Password, DNI, Usuario, Telefono)
                  VALUES (?, ?, ?, ?, ?, ?, ?)";
    $stmtInsert = $db->prepare($sqlInsert);
    $stmtInsert->execute([$nombre, $apellidos, $email, $passwordHash, $dni, $usuario, $telefono]);

    $response['success'] = true;
    $response['message'] = "Usuario registrado correctamente.";
} catch (PDOException $e) {
    $response['message'] = "Error en el servidor: " . $e->getMessage();
}

echo json_encode($response);
