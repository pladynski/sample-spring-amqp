package pl.piomin.services.amqp.listener;

public class ListenerFacade {
  public static long hostPid() { return ProcessHandle.current().pid(); }
  public static String onTopicMessage(int id, String message, String type) {
    System.out.println("[listener pid=" + hostPid() + "] onTopicMessage id=" + id);
    SampleMessage m = new SampleMessage(id, message, type);
    // same as ListenerComponent: log
    org.slf4j.LoggerFactory.getLogger(ListenerFacade.class).info("Message received: {}", m);
    return "OK:" + id;
  }
  public static String onDirectMessage(int id, String message, String type) {
    System.out.println("[listener pid=" + hostPid() + "] onDirectMessage id=" + id);
    SampleMessage m = new SampleMessage(id, message, type);
    org.slf4j.LoggerFactory.getLogger(ListenerFacade.class).info("Message received: {}", m);
    return "OK:" + id;
  }
}
