package pl.piomin.samples.amqp.producer;

/** Portable Graftcode DTO for SampleMessage (primitives + String only). */
public class SampleMessageDto {

	public int id;
	public String message;
	public String type;

	public SampleMessageDto() {
	}

	public SampleMessageDto(int id, String message, String type) {
		this.id = id;
		this.message = message;
		this.type = type;
	}

	public static SampleMessageDto from(SampleMessage msg) {
		return new SampleMessageDto(msg.getId().intValue(), msg.getMessage(), msg.getType());
	}

	@Override
	public String toString() {
		return "SampleMessageDto{id=" + id + ", message='" + message + "', type='" + type + "'}";
	}
}
