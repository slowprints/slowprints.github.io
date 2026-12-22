package com.spring.store.ping;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Keep-awake check for the uptime pinger (.github/workflows/keep-awake.yml). Open to everyone and
// never touches the database, so pinging it keeps the Render server awake while Neon can still
// go to sleep (Neon's free plan only has 100 compute-hours a month - not enough to run 24/7).
@RestController
public class PingResource {

	@GetMapping("/ping")
	public String ping() {
		return "ok";
	}

}
