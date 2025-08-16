package it.elia.f1betting.service.session;

import it.elia.f1betting.controller.model.SessionResponse;
import it.elia.f1betting.persistence.entity.DriverEntity;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface SessionWriterService {
     CompletableFuture<Void> storeSessions(final List<SessionResponse> sessions, final Map<Integer, DriverEntity> driverMap);
}