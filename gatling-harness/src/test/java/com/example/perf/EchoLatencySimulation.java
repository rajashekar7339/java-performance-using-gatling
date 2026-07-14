package com.example.perf;

import com.example.perf.config.PerfConfig;
import com.example.perf.scenarios.ProxyScenarios;

import static io.gatling.javaapi.core.CoreDsl.global;

public class EchoLatencySimulation extends BaseSimulation {

    {
        setUp(injectLoad(ProxyScenarios.echoLatencyScenario()))
                .protocols(httpProtocol)
                .assertions(
                        global().successfulRequests().percent().gte(PerfConfig.successRateMin()),
                        global().responseTime().percentile(95.0).lt(PerfConfig.p95MaxMs() + PerfConfig.echoDelayMs())
                );
    }
}
