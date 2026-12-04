package com.skilltargets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Draws a small target icon on skills that have a target.
 * <p>
 * The icons are drawn while the game draws the skills tab, right after the "Total level" box: that's
 * after every skill, but before the skill tooltip, which the game draws last. So the tooltip covers
 * the icons the same way it covers the skills, in every frame, including when the game rebuilds the
 * tooltip on an XP drop.
 */
class SkillTargetsOverlay extends Overlay
{
	private static final int ICON_SIZE = 9;
	private static final int ICON_MARGIN = 1;
	private static final Color ICON_RED = new Color(200, 30, 30);
	private static final Color ICON_WHITE = new Color(240, 240, 240);
	private static final Color ICON_OUTLINE = Color.BLACK;

	private final Client client;
	private final SkillTargetsPlugin plugin;
	private final SkillTargetsConfig config;

	@Inject
	SkillTargetsOverlay(Client client, SkillTargetsPlugin plugin, SkillTargetsConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.MANUAL);
		drawAfterLayer(InterfaceID.Stats.TOTAL);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Map<Skill, SkillTarget> targets = plugin.getTargets();
		if (!config.showTargetIcon() || targets.isEmpty())
		{
			return null;
		}

		for (Skill skill : targets.keySet())
		{
			Integer componentId = SkillComponents.componentFor(skill);
			Widget widget = componentId == null ? null : client.getWidget(componentId);
			if (widget != null && !widget.isHidden())
			{
				drawTargetIcon(graphics, widget.getBounds());
			}
		}
		return null;
	}

	/**
	 * A small red and white bullseye in the top-right corner of the skill, marking that it has a target.
	 */
	private static void drawTargetIcon(Graphics2D graphics, Rectangle bounds)
	{
		int x = bounds.x + bounds.width - ICON_SIZE - ICON_MARGIN;
		int y = bounds.y + ICON_MARGIN;

		Object previous = graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		graphics.setColor(ICON_RED);
		graphics.fillOval(x, y, ICON_SIZE, ICON_SIZE);
		graphics.setColor(ICON_WHITE);
		graphics.fillOval(x + 2, y + 2, ICON_SIZE - 4, ICON_SIZE - 4);
		graphics.setColor(ICON_RED);
		graphics.fillOval(x + 3, y + 3, ICON_SIZE - 6, ICON_SIZE - 6);
		graphics.setColor(ICON_OUTLINE);
		graphics.drawOval(x, y, ICON_SIZE - 1, ICON_SIZE - 1);

		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, previous);
	}
}
