package it.elia.f1betting.service.session;

import it.elia.f1betting.controller.model.SessionResponse;

import java.util.List;

public interface SessionReaderService {
    List<SessionResponse> listSessions(String sessionType, Integer year, String country);
}