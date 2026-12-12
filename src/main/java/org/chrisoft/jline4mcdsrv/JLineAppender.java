package org.chrisoft.jline4mcdsrv;

import net.minecraft.server.Bootstrap;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.jline.reader.LineReader;

import java.io.PrintWriter;

import static org.chrisoft.jline4mcdsrv.Console.applyMinecraftStyle;

public class JLineAppender extends AbstractAppender {

	protected final LineReader lr;
	protected final RewritePolicy rewritePolicy;

	@SuppressWarnings("deprecation") // allows running on 1.16 and 1.17+
	public JLineAppender(LineReader lr, Filter filter, RewritePolicy rewritePolicy) {
		super("JLine", filter, PatternLayout.newBuilder().withPattern(JLineForMcDSrvMain.CONFIG.logPattern).withDisableAnsi(false).build(), false);
		this.lr = lr;
		this.rewritePolicy = rewritePolicy;
	}

	public RewritePolicy getRewritePolicy() {
		return this.rewritePolicy;
	}

	@Override
	public void append(LogEvent event) {
		if (rewritePolicy != null)
			event = rewritePolicy.rewrite(event);

		if (lr.isReading())
			lr.callWidget(lr.CLEAR);

		String s = getLayout().toSerializable(event).toString();
		if (JLineForMcDSrvMain.CONFIG.applyMinecraftStyle)
			s = applyMinecraftStyle(s);

		PrintWriter writer = null;

		try {
			writer = lr.getTerminal().writer();  // throws IllegalStateException when terminal is closed (JVM is shutting down)
			writer.print(s);
		} catch (IllegalStateException e) {
			// fallback to writing to stdout directly
			Bootstrap.STDOUT.print(s);
		}

		if (lr.isReading()) {
			lr.callWidget(lr.REDRAW_LINE);
			lr.callWidget(lr.REDISPLAY);
		}

		if (writer != null) {
			writer.flush();
		} else {
			Bootstrap.STDOUT.flush();
		}
	}
}
