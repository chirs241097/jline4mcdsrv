package org.chrisoft.jline4mcdsrv;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.ParsedCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.chrisoft.jline4mcdsrv.JLineForMcDSrvConfig.StyleColor;
import org.jline.reader.Highlighter;
import org.jline.reader.LineReader;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;

import java.util.regex.Pattern;

import static org.chrisoft.jline4mcdsrv.Console.applyMinecraftStyle;

public class MinecraftCommandHighlighter implements Highlighter
{
	private final CommandDispatcher<CommandSourceStack> cmdDispatcher;
	private final MinecraftServer srv;

	public MinecraftCommandHighlighter(CommandDispatcher<CommandSourceStack> cmdDispatcher, MinecraftServer srv)
	{
		this.cmdDispatcher = cmdDispatcher;
		this.srv = srv;
	}

	private static void appendReformattedArgument(AttributedStringBuilder sb, String argument, AttributedStyle defaultStyle) {
		String[] tokens = argument.split("§", -1);

		if (!tokens[0].isEmpty())
			sb.append(tokens[0], defaultStyle);

		AttributedStyle style = defaultStyle;

		for (int j = 1; j < tokens.length; j++) {
			String t = tokens[j];

			if (!t.isEmpty())
				style = applyMinecraftStyle(t.charAt(0), style, defaultStyle);

			sb.append("§", style);
			if (!t.isEmpty())
				sb.append(t, style);
		}
	}

	@Override
	public AttributedString highlight(LineReader reader, String buffer)
	{
		var cmdSrc = srv.createCommandSourceStack();
		if (cmdSrc == null)
			return new AttributedString(buffer);

		StyleColor[] colors = JLineForMcDSrvMain.CONFIG.highlightColors;
		String[] lines = buffer.split("\\n", -1);
		AttributedStringBuilder sb = new AttributedStringBuilder();

		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];

			if (line.startsWith("/")) {
				sb.append("/", AttributedStyle.DEFAULT);
				line = line.substring(1);
			}

			ParseResults<CommandSourceStack> parsed = cmdDispatcher.parse(line, cmdSrc);

			int pos = 0;
			int component = -1;
			for (ParsedCommandNode<CommandSourceStack> pcn : parsed.getContext().getNodes()) {
				if (++component >= colors.length)
					component = 0;

				int start = pcn.getRange().getStart();
				int end = Math.min(pcn.getRange().getEnd(), line.length());

				if (start >= line.length())
					break;

				sb.append(line.substring(pos, start), AttributedStyle.DEFAULT);

				String argument = line.substring(start, end);
				AttributedStyle argumentStyle = AttributedStyle.DEFAULT.foreground(colors[component].ordinal());

				if (JLineForMcDSrvMain.CONFIG.applyMinecraftStyle) {
					appendReformattedArgument(sb, argument, argumentStyle);
				} else {
					sb.append(argument, argumentStyle);
				}

				pos = end;
			}
			if (pos < line.length())
				sb.append(line.substring(pos), AttributedStyle.DEFAULT);

			if (i != lines.length - 1)
				sb.append("\n", AttributedStyle.DEFAULT);
		}

		return sb.toAttributedString();
	}

	@Override
	public void setErrorPattern(Pattern errorPattern)
	{
	}

	@Override
	public void setErrorIndex(int errorIndex)
	{
	}
}
