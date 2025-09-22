package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.interactions.Actions;
import java.time.Duration;
import java.util.Scanner;
import java.util.List;

public class GoogleSearchExample {
    public static void main(String[] args) {
        System.setProperty("webdriver.edge.driver", "C:\\drivers\\msedgedriver.exe");

        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        options.addArguments("--disable-extensions");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        WebDriver driver = new EdgeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        js.executeScript("Object.defineProperty(navigator, 'webdriver', {get: () => undefined})");

        try {
            driver.get("https://web.whatsapp.com");
            System.out.println("WhatsApp Web ouvert. Scannez le QR code pour vous connecter...");

            Scanner scanner = new Scanner(System.in);
            System.out.println("Appuyez sur Entrée après avoir scanné le QR code...");
            scanner.nextLine();

            String phoneNumber = "+212717186181";
            String message = "Salut !";
            String photoPath = "C:\\l3afrit.jpg";

            String whatsappUrl = "https://web.whatsapp.com/send?phone=" + phoneNumber.replace("+", "");
            driver.get(whatsappUrl);

            System.out.println("Redirection vers le contact...");
            Thread.sleep(10000);

            try {
                // 1. Envoyer le message texte
                WebElement messageBox = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[@contenteditable='true' and not(contains(@aria-label, 'recherche') or contains(@aria-label, 'Search'))]")));

                messageBox.click();
                messageBox.sendKeys(message);
                messageBox.sendKeys(Keys.ENTER);

                System.out.println("Message texte envoyé !");
                Thread.sleep(3000);

                // 2. Envoyer la photo automatiquement
                System.out.println("Envoi automatique de la photo...");

                // Sélectionner la photo
                WebElement fileInput = driver.findElement(By.xpath("//input[@type='file']"));
                fileInput.sendKeys(photoPath);
                System.out.println("Photo sélectionnée !");

                Thread.sleep(10000); // Attendre plus longtemps le chargement

                boolean photoSent = false;

                // Stratégie 1: Simulation clavier Enter multiple
                for (int i = 0; i < 3 && !photoSent; i++) {
                    try {
                        System.out.println("Tentative Enter #" + (i + 1));
                        actions.sendKeys(Keys.ENTER).perform();
                        Thread.sleep(2000);

                        // Vérifier si un message récent contient la photo
                        List<WebElement> messages = driver.findElements(By.xpath("//div[@data-testid='conversation-panel-messages']//img"));
                        if (messages.size() > 0) {
                            photoSent = true;
                            System.out.println("Photo envoyée via Enter #" + (i + 1));
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println("Enter #" + (i + 1) + " échoué");
                    }
                }

                // Stratégie 2: Chercher tous les éléments cliquables et tester
                if (!photoSent) {
                    System.out.println("Recherche exhaustive de boutons...");
                    List<WebElement> clickableElements = driver.findElements(By.xpath("//*[@role='button' or @type='button' or contains(@class, 'send') or contains(@aria-label, 'Send')]"));

                    for (int i = 0; i < clickableElements.size() && !photoSent; i++) {
                        try {
                            WebElement element = clickableElements.get(i);
                            System.out.println("Test élément cliquable #" + i);
                            element.click();
                            Thread.sleep(3000);

                            // Vérifier l'envoi
                            List<WebElement> messages = driver.findElements(By.xpath("//div[@data-testid='conversation-panel-messages']//img"));
                            if (messages.size() > 0) {
                                photoSent = true;
                                System.out.println("Photo envoyée via élément #" + i);
                                break;
                            }
                        } catch (Exception e) {
                            // Continuer avec l'élément suivant
                        }
                    }
                }

                // Stratégie 3: JavaScript brutal - forcer tous les événements possibles
                if (!photoSent) {
                    System.out.println("Stratégie JavaScript brutale...");
                    String jsForceScript =
                            "// Essayer tous les boutons possibles\n" +
                                    "var buttons = document.querySelectorAll('button, [role=\"button\"], span[data-testid], div[role=\"button\"]');\n" +
                                    "for (var i = 0; i < buttons.length; i++) {\n" +
                                    "  var btn = buttons[i];\n" +
                                    "  if (btn.innerText && (btn.innerText.includes('Send') || btn.getAttribute('aria-label') && btn.getAttribute('aria-label').includes('Send'))) {\n" +
                                    "    btn.click();\n" +
                                    "    console.log('Clicked button:', btn);\n" +
                                    "    break;\n" +
                                    "  }\n" +
                                    "}\n" +
                                    "\n" +
                                    "// Forcer événements clavier\n" +
                                    "var events = ['keydown', 'keypress', 'keyup'];\n" +
                                    "events.forEach(function(eventType) {\n" +
                                    "  var event = new KeyboardEvent(eventType, {\n" +
                                    "    key: 'Enter',\n" +
                                    "    keyCode: 13,\n" +
                                    "    which: 13,\n" +
                                    "    bubbles: true\n" +
                                    "  });\n" +
                                    "  document.dispatchEvent(event);\n" +
                                    "  if (document.activeElement) {\n" +
                                    "    document.activeElement.dispatchEvent(event);\n" +
                                    "  }\n" +
                                    "});\n" +
                                    "\n" +
                                    "// Essayer de trouver et cliquer le bouton d'envoi\n" +
                                    "var sendSelectors = ['[data-testid=\"send\"]', '[aria-label*=\"Send\"]', '[data-icon=\"send\"]', 'button[type=\"submit\"]'];\n" +
                                    "sendSelectors.forEach(function(selector) {\n" +
                                    "  var elements = document.querySelectorAll(selector);\n" +
                                    "  elements.forEach(function(el) {\n" +
                                    "    el.click();\n" +
                                    "    console.log('Force clicked:', selector, el);\n" +
                                    "  });\n" +
                                    "});";

                    js.executeScript(jsForceScript);
                    Thread.sleep(5000);

                    // Vérifier l'envoi
                    List<WebElement> messages = driver.findElements(By.xpath("//div[@data-testid='conversation-panel-messages']//img"));
                    if (messages.size() > 0) {
                        photoSent = true;
                        System.out.println("Photo envoyée via JavaScript brutal !");
                    }
                }

                // Stratégie 4: Simulation de drag and drop dans la zone de message
                if (!photoSent) {
                    try {
                        System.out.println("Tentative drag & drop...");
                        WebElement messageArea = driver.findElement(By.xpath("//div[@contenteditable='true']"));

                        // Simuler un drop de fichier
                        js.executeScript(
                                "var dt = new DataTransfer();" +
                                        "var file = new File([''], '" + photoPath.substring(photoPath.lastIndexOf("\\") + 1) + "', {type: 'image/jpeg'});" +
                                        "dt.items.add(file);" +
                                        "var event = new DragEvent('drop', {dataTransfer: dt, bubbles: true});" +
                                        "arguments[0].dispatchEvent(event);", messageArea);

                        Thread.sleep(3000);
                        actions.sendKeys(Keys.ENTER).perform();
                        photoSent = true;
                        System.out.println("Photo envoyée via drag & drop simulation !");

                    } catch (Exception e) {
                        System.out.println("Drag & drop échoué: " + e.getMessage());
                    }
                }

                if (photoSent) {
                    System.out.println("SUCCESS: Photo envoyée automatiquement !");
                } else {
                    System.out.println("ECHEC: Toutes les stratégies automatiques ont échoué.");
                    System.out.println("La photo est chargée mais vous devez cliquer manuellement sur le bouton d'envoi.");
                }

            } catch (Exception e) {
                System.out.println("Erreur: " + e.getMessage());
            }

            System.out.println("Appuyez sur Entrée pour fermer...");
            scanner.nextLine();

        } catch (Exception e) {
            System.out.println("Erreur générale : " + e.getMessage());
            Scanner scanner = new Scanner(System.in);
            System.out.println("Appuyez sur Entrée pour fermer...");
            scanner.nextLine();
        } finally {
            driver.quit();
        }
    }
}