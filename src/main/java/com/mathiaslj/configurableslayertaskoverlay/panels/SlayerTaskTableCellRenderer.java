package com.mathiaslj.configurableslayertaskoverlay.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;

public class SlayerTaskTableCellRenderer extends JPanel implements TableCellRenderer
{
	private static final Border UNSELECTED_BORDER = BorderFactory.createEmptyBorder(5, 10, 5, 10);

	private final JTextArea textArea;
	private final ConfigManager configManager;
	private final SlayerTaskConfigPanel panel;

	public SlayerTaskTableCellRenderer(SlayerTaskConfigPanel panel, ConfigManager configManager)
	{
		this.panel = panel;
		this.configManager = configManager;
		this.textArea = makeTextArea();

		setLayout(new BorderLayout());
		setOpaque(true);
		textArea.setMargin(new Insets(5, 5, 5, 0));
		add(textArea, BorderLayout.CENTER);
	}

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
	{
		SlayerTaskListItem item = (SlayerTaskListItem) value;

		if (item.isHeader())
		{
			textArea.setText(item.getHeader());
			textArea.setForeground(Color.WHITE);
			textArea.setBackground(ColorScheme.DARK_GRAY_COLOR);
			setBackground(ColorScheme.DARK_GRAY_COLOR);
			textArea.setBorder(UNSELECTED_BORDER);
		}
		else
		{
			String taskName = item.getTask().getName();
			String notes = configManager.getConfiguration("slayer-task-notes", taskName.toLowerCase());

			String displayText = taskName;
			if (notes != null && !notes.isEmpty())
			{
				displayText += "\n" + notes;
			}
			textArea.setText(displayText);

			Color taskColor = configManager.getConfiguration("slayer-task-color", taskName.toLowerCase(), Color.class);
			textArea.setForeground(taskColor != null ? taskColor : Color.WHITE);

			boolean hovered = panel.getHoveredRow() == row;
			textArea.setBackground(hovered ? ColorScheme.DARK_GRAY_HOVER_COLOR : ColorScheme.DARKER_GRAY_COLOR);
			textArea.setOpaque(true);
			textArea.setBorder(UNSELECTED_BORDER);
			setBackground(ColorScheme.DARK_GRAY_COLOR);
		}

		adjustRowHeight(table, row);
		return this;
	}

	private void adjustRowHeight(JTable table, int row)
	{
		int prefHeight = textArea.getPreferredSize().height + getInsets().top + getInsets().bottom;
		if (table.getRowHeight(row) != prefHeight)
		{
			table.setRowHeight(row, prefHeight + 6);
		}
	}

	private static JTextArea makeTextArea()
	{
		JTextArea ta = new JTextArea();
		ta.setLineWrap(true);
		ta.setWrapStyleWord(true);
		ta.setOpaque(false);
		ta.setEditable(false);
		ta.setFocusable(false);
		ta.setBorder(new EmptyBorder(0, 0, 0, 0));
		return ta;
	}
}
