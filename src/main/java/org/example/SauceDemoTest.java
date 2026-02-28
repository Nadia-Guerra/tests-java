package org.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class SauceDemoTest {

    public static void main(String[] args) {

        String[] usuarios = {
                "standard_user",
                "locked_out_user",
                "problem_user",
                "performance_glitch_user",
                "error_user",
                "visual_user"
        };

        WebDriverManager.chromedriver().setup();

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   LOG - PRUEBAS SAUCEDEMO - SELENIUM JAVA    ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        for (String user : usuarios) {

            ChromeOptions options = new ChromeOptions();
            WebDriver driver = new ChromeDriver(options);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            try {
                System.out.println("\n------------------------------------------------");
                System.out.println("► Probando usuario: " + user);

                driver.get("https://www.saucedemo.com/");

                // Login
                driver.findElement(By.id("user-name")).sendKeys(user);
                driver.findElement(By.id("password")).sendKeys("secret_sauce");
                driver.findElement(By.id("login-button")).click();

                // Esperar a que cargue resultado del login
                Thread.sleep(2000);

                String urlActual = driver.getCurrentUrl();

                if (urlActual.contains("inventory.html")) {
                    System.out.println("✔ LOGIN EXITOSO para: " + user);

                    // Esperar que aparezcan los botones
                    wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                            By.className("btn_inventory")
                    ));

                    // Agregar 4 artículos al carrito
                    for (int i = 0; i < 4; i++) {
                        List<WebElement> botones = driver.findElements(By.className("btn_inventory"));
                        if (botones.isEmpty()) break;
                        botones.get(0).click();
                        System.out.println("  → Artículo " + (i + 1) + " agregado.");
                        Thread.sleep(500);
                    }

                    // Leer el contador del carrito
                    String total = driver.findElement(By.className("shopping_cart_badge")).getText();
                    System.out.println("✔ RESULTADO: Usuario [" + user + "] → " + total + " artículos en el carrito.");

                } else {
                    // Login fallido — capturar mensaje de error
                    List<WebElement> errorBox = driver.findElements(By.cssSelector("[data-test='error']"));
                    if (!errorBox.isEmpty()) {
                        System.out.println("✘ ACCESO DENEGADO para [" + user + "]: " + errorBox.get(0).getText());
                    } else {
                        System.out.println("✘ RESULTADO: Usuario [" + user + "] no pudo entrar (sin mensaje de error visible).");
                    }
                }

            } catch (Exception e) {
                System.out.println("✘ ERROR con [" + user + "]: " + e.getMessage());
            } finally {
                driver.quit();
                System.out.println("  [Navegador cerrado para: " + user + "]");
            }
        }

        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║           TODAS LAS PRUEBAS FINALIZADAS      ║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}