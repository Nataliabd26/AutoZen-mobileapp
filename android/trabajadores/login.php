<?php
// android/trabajadores/login.php
header('Content-Type: application/json');
include '../conexion.php';

try {
    $email = isset($_GET['email']) ? trim($_GET['email']) : '';
    $password = isset($_GET['password']) ? $_GET['password'] : '';

    // Devuelve array vacío si faltan datos (la app lo interpreta como credenciales incorrectas)
    if ($email === '' || $password === '') {
        echo json_encode([]);
        exit;
    }

    // Busca el trabajador por Email
    $sql = "SELECT 
                ID       AS id,
                Email    AS email,
                Password AS password_hash,
                Nombre   AS nombre,
                Apellidos AS apellidos,
                DNI      AS dni,
                Rol      AS rol,
                ID_filial AS id_filial
            FROM Trabajadores
            WHERE Email = :email
            LIMIT 1";
    $stmt = $db->prepare($sql);
    $stmt->bindParam(':email', $email, PDO::PARAM_STR);
    $stmt->execute();

    $row = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$row) {
        echo json_encode([]);
        exit;
    }

    // Verifica el hash bcrypt (tus inserts ya usan $2y$10$...)
    if (!password_verify($password, $row['password_hash'])) {
        echo json_encode([]);
        exit;
    }

    // Prepara salida sin incluir el hash
    $out = [
        "id"        => (int)$row['id'],
        "nombre"    => $row['nombre'],
        "apellidos" => $row['apellidos'],
        "email"     => $row['email'],
        "dni"       => $row['dni'],
        "rol"       => $row['rol'],
        "id_filial" => isset($row['id_filial']) ? (int)$row['id_filial'] : null
    ];

    echo json_encode([$out]);

} catch (PDOException $e) {
    // Puedes devolver [] para unificar manejo de errores en cliente si prefieres
    echo json_encode(["error" => "Error: " . $e->getMessage()]);
}
