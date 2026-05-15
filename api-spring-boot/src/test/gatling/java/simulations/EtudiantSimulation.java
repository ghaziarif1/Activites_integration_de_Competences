package simulations;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;
import io.gatling.javaapi.http.HttpProtocolBuilder;

public class EtudiantSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    ScenarioBuilder scn = scenario("Test de charge - Étudiants")
            .exec(http("GET /api/etudiants - Liste complète")
                    .get("/api/etudiants")
                    .check(status().is(200)))
            .pause(Duration.ofMillis(500))
            .exec(http("GET /api/etudiants?annee=2023 - Filtrage par année")
                    .get("/api/etudiants?annee=2023")
                    .check(status().is(200)))
            .pause(Duration.ofMillis(300))
            .exec(http("GET /api/etudiants/1 - Détail étudiant")
                    .get("/api/etudiants/1")
                    .check(status().is(200)));

    {
        setUp(
                scn.injectOpen(
                        rampUsers(50).during(Duration.ofSeconds(30))
                )
        ).protocols(httpProtocol)
         .assertions(
                 global().responseTime().max().lt(1000), // Temps de réponse max < 1s
                 global().successfulRequests().percent().gt(95.0) // Taux de succès > 95%
         );
    }
}