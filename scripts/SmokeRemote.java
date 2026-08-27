import com.hypertube.sdk.InvocationContext;
import com.hypertube.sdk.RuntimeBridge;

/**
 * Separate-JVM caller. Talks to listener Graftcode node over WS.
 */
public class SmokeRemote {

	public static void main(String[] args) {
		long callerPid = ProcessHandle.current().pid();
		String listenerHost = env("LISTENER_GRAFT_HOST", "ws://localhost:19380/ws");
		System.out.println("== Graftcode min smoke (remote listener) ==");
		System.out.println("caller pid          = " + callerPid);
		System.out.println("listener host       = " + listenerHost);

		InvocationContext facade = RuntimeBridge.webSocket(
				new com.hypertube.utils.connectiondata.WsConnectionData(listenerHost))
				.jvm().getType("pl.piomin.services.amqp.listener.ListenerFacade").execute();

		long hostPid = ((Number) facade.invokeStaticMethod("hostPid").execute().getValue()).longValue();
		System.out.println("listener.hostPid()  = " + hostPid);

		if (hostPid == callerPid) {
			fail("listener.hostPid() equals caller pid — call stayed in-process");
		}

		Object result = facade.invokeStaticMethod("onTopicMessage",
				Integer.valueOf(1), "abc", "topic").execute().getValue();
		System.out.println("onTopicMessage(1,\"abc\",\"topic\") = " + result);
		if (result == null || !String.valueOf(result).startsWith("OK:1")) {
			fail("expected OK:1, got " + result);
		}

		System.out.println("REMOTE PROOF: caller pid=" + callerPid + " listener pid=" + hostPid
				+ " — SmokeRemote crossed WS to other process.");
		System.out.println("SMOKE TEST PASSED");
		System.exit(0);
	}

	private static String env(String key, String fallback) {
		String value = System.getenv(key);
		if (value == null || value.trim().isEmpty()) {
			return fallback;
		}
		return value.trim();
	}

	private static void fail(String message) {
		System.out.println("SMOKE TEST FAILED: " + message);
		throw new IllegalStateException(message);
	}
}
