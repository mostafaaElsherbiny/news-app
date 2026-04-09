package com.example;

import com.example.service.ApplicationService;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.http.HttpServer;

public class MainVerticle extends AbstractVerticle {

    private ApplicationService applicationService;

    @Override
    public void start(Promise<Void> startPromise) {
        // Initialize all application services
        applicationService = new ApplicationService(vertx, config());

        applicationService.start()
            .onSuccess(v -> {
                startHttpServer(startPromise);
            })
            .onFailure(err -> {
                System.err.println("Failed to start application: " + err.getMessage());
                startPromise.fail(err);
            });
    }

    @Override
    public void stop(Promise<Void> stopPromise) {
        if (applicationService != null) {
            applicationService.stop()
                .onSuccess(v -> stopPromise.complete())
                .onFailure(stopPromise::fail);
        } else {
            stopPromise.complete();
        }
    }

    private void startHttpServer(Promise<Void> startPromise) {
        int port = config().getInteger("http.port", 8080);

        HttpServer server = vertx.createHttpServer();
        server.requestHandler(applicationService.getRouter())
            .listen(port)
            .onSuccess(http -> {
                System.out.println("HTTP server started on port " + port);
                startPromise.complete();
            })
            .onFailure(err -> {
                System.err.println("Failed to start HTTP server: " + err.getMessage());
                startPromise.fail(err);
            });
    }
}
