package steps;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Quando;
import io.cucumber.java.pt.Então;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LearnWorldsSteps {

    // Driver único, criado sob demanda (sem Hooks)
    private static WebDriver DRIVER;

    private static synchronized WebDriver getDriver() {
        if (DRIVER == null) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            // options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage"); // uso em CI
            DRIVER = new ChromeDriver(options);

            // Fecha o navegador ao encerrar a JVM
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try { DRIVER.quit(); } catch (Exception ignored) {}
            }));
        }
        return DRIVER;
    }

    private WebDriver driver() { return getDriver(); }

    // NÃO use o nome "wait" (colide com Object.wait). Use um helper com outro nome:
    private WebDriverWait driverWait() { return new WebDriverWait(driver(), Duration.ofSeconds(10)); }

    // Medição de desempenho
    private long startTimeMs;
    private long elapsedMs;

    // Config e seletores
    private static final String BASE_URL = "https://iterasys.learnworlds.com/home";
    private static final By LOGO = By.cssSelector("img.site-logo, a.navbar-brand img");
    private static final By MAIN_CONTENT = By.cssSelector("main, div.main-content, main[role='main']");
    private static final By COURSES_LIST = By.cssSelector("ul.courses-list, section.courses, div.courses-list");
    private static final By ANY_BUTTON = By.tagName("button");
    private static final By VIDEO_TAG = By.tagName("video");
    private static final By PLAY_BUTTON = By.cssSelector("button.play, .plyr__control[data-plyr='play'], button.play-button");

    @Dado("acesso a URL principal da plataforma LearnWorlds")
    public void acessoUrlPrincipal() {
        startTimeMs = System.currentTimeMillis();
        driver().get(BASE_URL);
    }

    @Quando("a pagina for carregada")
    public void paginaCarregada() {
        driverWait().until(ExpectedConditions.visibilityOfElementLocated(LOGO));
        elapsedMs = System.currentTimeMillis() - startTimeMs;
    }

    @Então("todos os elementos visuais devem aparecer em ate {int} segundos")
    public void elementosVisuaisAteSegundos(int segundos) {
        assertThat("Tempo de carregamento excedido",
                elapsedMs, lessThanOrEqualTo(segundos * 1000L));
    }

    @Então("não deve haver travamentos ou carregamento parcial")
    public void semTravamentosOuParcial() {
        assertThat(driver().findElements(LOGO).size(), greaterThan(0));
        assertThat("Título vazio indica carregamento parcial",
                driver().getTitle(), not(isEmptyOrNullString()));
    }

    @Dado("estou na plataforma LearnWorlds")
    public void estouNaPlataforma() {
        driver().get(BASE_URL);
        driverWait().until(ExpectedConditions.visibilityOfElementLocated(MAIN_CONTENT));
    }

    @Quando("clico em um menu principal como {string} ou {string}")
    public void clicoEmMenuPrincipal(String menu1, String menu2) {
        WebElement menu;
        try {
            menu = driverWait().until(ExpectedConditions.elementToBeClickable(By.linkText(menu1)));
        } catch (TimeoutException e) {
            menu = driverWait().until(ExpectedConditions.elementToBeClickable(By.linkText(menu2)));
        }

        startTimeMs = System.currentTimeMillis();
        menu.click();
        driverWait().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(MAIN_CONTENT),
                ExpectedConditions.visibilityOfElementLocated(COURSES_LIST)
        ));
        elapsedMs = System.currentTimeMillis() - startTimeMs;
    }

    @Então("a nova página deve ser exibida em no máximo {int} segundos")
    public void novaPaginaEmNoMaximoSegundos(int segundos) {
        assertThat("Tempo de navegação excedido",
                elapsedMs, lessThanOrEqualTo(segundos * 1000L));
    }

    @Então("os botões devem estar interativos imediatamente")
    public void botoesInterativosImediatamente() {
        WebElement btn = driverWait().until(ExpectedConditions.elementToBeClickable(ANY_BUTTON));
        assertThat("Botão não está interativo", btn.isEnabled(), is(true));
    }

    @Dado("estou acessando a plataforma entre {int}h e {int}h")
    public void estouAcessandoNoHorarioDePico(int hIni, int hFim) {
        driver().get(BASE_URL);
        driverWait().until(ExpectedConditions.visibilityOfElementLocated(MAIN_CONTENT));
        // Se quiser validar horário de execução, checar LocalTime.now()
    }

    @Quando("navego entre diferentes seções")
    public void navegoEntreDiferentesSecoes() {
        WebElement link = driverWait().until(ExpectedConditions.elementToBeClickable(By.linkText("Courses")));
        startTimeMs = System.currentTimeMillis();
        link.click();
        driverWait().until(ExpectedConditions.visibilityOfElementLocated(COURSES_LIST));
        elapsedMs = System.currentTimeMillis() - startTimeMs;
    }

    @Então("o tempo de resposta deve permanecer abaixo de {int} segundos")
    public void tempoDeRespostaAbaixoDeSegundos(int segundos) {
        assertThat("Tempo de resposta excedido",
                elapsedMs, lessThanOrEqualTo(segundos * 1000L));
    }

    @Então("não deve ocorrer erro de timeout ou travamento de tela")
    public void naoDeveOcorrerTimeoutOuTravamento() {
        assertThat("Página sem título após navegação",
                driver().getTitle(), not(isEmptyOrNullString()));
        assertThat("Overlay de loading persistente",
                driver().findElements(By.cssSelector(".loading, .spinner, .modal-backdrop")).size(),
                lessThanOrEqualTo(1));
    }

    @Dado("estou em um curso da plataforma LearnWorlds")
    public void estouEmUmCurso() {
        driver().get(BASE_URL + "/CURSO_EXEMPLO"); // ajuste para a rota real do curso
        driverWait().until(ExpectedConditions.visibilityOfElementLocated(MAIN_CONTENT));
    }

    @Quando("clico para assistir uma video aula")
    public void clicoParaAssistirUmaVideoAula() {
        WebElement play = driverWait().until(ExpectedConditions.elementToBeClickable(PLAY_BUTTON));
        startTimeMs = System.currentTimeMillis();
        play.click();
        driverWait().until(ExpectedConditions.visibilityOfElementLocated(VIDEO_TAG));
        elapsedMs = System.currentTimeMillis() - startTimeMs;
    }

    @Então("o player deve iniciar o video em ate {int} segundos")
    public void playerDeveIniciarEmAteSegundos(int segundos) {
        assertThat("Início do vídeo excedeu o limite",
                elapsedMs, lessThanOrEqualTo(segundos * 1000L));
    }

    @Então("o video deve ser reproduzido sem travar")
    public void oVideoDeveSerReproduzidoSemTravar() {
        JavascriptExecutor js = (JavascriptExecutor) driver();
        Boolean isPlaying = (Boolean) js.executeScript(
            "const v=document.querySelector('video'); if(!v) return false;" +
            "return !!(v.currentTime>0 && !v.paused && !v.ended && v.readyState>=2);"
        );
        assertThat("Vídeo não está reproduzindo", isPlaying, is(true));

        double t0 = ((Number) js.executeScript("return document.querySelector('video')?.currentTime || 0;")).doubleValue();
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        double t1 = ((Number) js.executeScript("return document.querySelector('video')?.currentTime || 0;")).doubleValue();
        assertThat("Vídeo parece travado (sem progresso)", t1, greaterThan(t0 + 0.25));
    }
}
