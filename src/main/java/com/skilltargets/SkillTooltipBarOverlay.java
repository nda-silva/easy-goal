package com.skilltargets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Draws the progress bar in the row {@link SkillTooltipExtender} reserved at the bottom of the game's
 * skill tooltip. Drawn above all widgets, so it sits on top of the tooltip.
 */
class SkillTooltipBarOverlay extends Overlay
{
	private static final int TOOLTIP_PADDING = 4;
	private static final int TOOLTIP_BAR_HEIGHT = 16;
	private static final Color TOOLTIP_BAR_BORDER = Color.BLACK;
	private static final Color TOOLTIP_BAR_EMPTY = new Color(90, 0, 0);

	private final Client client;
	private final SkillTargetsConfig config;
	private final SkillTooltipExtender tooltipExtender;

	@Inject
	SkillTooltipBarOverlay(Client client, SkillTargetsConfig config, SkillTooltipExtender tooltipExtender)
	{
		this.client = client;
		this.config = config;
		this.tooltipExtender = tooltipExtender;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Widget text = tooltipExtender.getExtendedText();
		SkillTarget target = tooltipExtender.getExtendedTarget();
		if (text == null || target == null || text.isHidden())
		{
			return null;
		}

		Rectangle boxBounds = tooltipExtender.getExtendedBounds();
		if (boxBounds == null)
		{
			Widget box = text.getParent();
			boxBounds = box != null ? box.getBounds() : text.getBounds();
		}

		double progress = target.getProgress(client.getSkillExperience(tooltipExtender.getExtendedSkill()));
		String percent = (int) Math.floor(progress * 100) + "%";

		graphics.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics fm = graphics.getFontMetrics();
		int x = boxBounds.x + TOOLTIP_PADDING;
		int width = boxBounds.width - TOOLTIP_PADDING * 2;
		int rowTop = boxBounds.y + boxBounds.height - SkillTooltipExtender.BAR_ROW_HEIGHT - TOOLTIP_PADDING / 2;
		int y = rowTop + (SkillTooltipExtender.BAR_ROW_HEIGHT - TOOLTIP_BAR_HEIGHT) / 2;
		if (width <= 0)
		{
			return null;
		}

		graphics.setColor(TOOLTIP_BAR_EMPTY);
		graphics.fillRect(x, y, width, TOOLTIP_BAR_HEIGHT);
		graphics.setColor(config.tooltipBarColor());
		graphics.fillRect(x, y, (int) Math.round(width * progress), TOOLTIP_BAR_HEIGHT);
		graphics.setColor(TOOLTIP_BAR_BORDER);
		graphics.drawRect(x, y, width - 1, TOOLTIP_BAR_HEIGHT - 1);

		// Center on the glyphs' actual drawn height; the font's ascent includes empty space above digits.
		Rectangle2D glyphs = graphics.getFont().createGlyphVector(graphics.getFontRenderContext(), percent).getVisualBounds();
		int textY = (int) Math.round(y + (TOOLTIP_BAR_HEIGHT - glyphs.getHeight()) / 2.0 - glyphs.getY());
		int textX = x + (width - fm.stringWidth(percent)) / 2;
		graphics.setColor(Color.BLACK);
		graphics.drawString(percent, textX + 1, textY + 1);
		graphics.setColor(Color.WHITE);
		graphics.drawString(percent, textX, textY);
		return null;
	}
}
