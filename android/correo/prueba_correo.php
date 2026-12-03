<?php
require 'correo.php';

enviarcorreo("test@ejemplo.com", "Prueba de correo", "Este es un <b>correo de prueba</b> usando Mailtrap y PHPMailer.");
?>
