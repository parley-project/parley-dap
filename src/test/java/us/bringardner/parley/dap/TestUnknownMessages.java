package us.bringardner.parley.dap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** A server answers what it does not understand with an error, where there is a seq to answer. */
public class TestUnknownMessages {

	private final List<String> sent = new ArrayList<>();
	private final List<Throwable> errors = new ArrayList<>();

	private DapEndpoint endpoint() {
		DapEndpoint e = new DapEndpoint(sent::add, null);
		e.setErrorListener(errors::add);
		return e;
	}

	@Test
	public void unknownTypeWithSeqGetsErrorResponse() {
		endpoint().receive("{\"seq\":5,\"type\":\"bogus\",\"command\":\"loupe/hello\"}");
		assertEquals(1, sent.size());
		String r = sent.get(0);
		assertTrue(r.contains("\"type\":\"response\""), r);
		assertTrue(r.contains("\"request_seq\":5"), r);
		assertTrue(r.contains("\"success\":false"), r);
		assertTrue(r.contains("\"command\":\"loupe/hello\""), r);
		assertEquals(1, errors.size());
	}

	@Test
	public void requestWithoutCommandGetsErrorResponse() {
		endpoint().receive("{\"seq\":6,\"type\":\"request\"}");
		assertEquals(1, sent.size());
		assertTrue(sent.get(0).contains("\"request_seq\":6"), sent.get(0));
		assertTrue(sent.get(0).contains("\"success\":false"), sent.get(0));
	}

	@Test
	public void noSeqIsOnlyReported() {
		endpoint().receive("{\"type\":\"bogus\"}");
		endpoint().receive("{\"type\":\"request\",\"command\":\"x\"}");
		assertTrue(sent.isEmpty());
		assertEquals(2, errors.size());
	}

	@Test
	public void notJsonIsOnlyReported() {
		endpoint().receive("not json");
		assertTrue(sent.isEmpty());
		assertEquals(1, errors.size());
	}
}
