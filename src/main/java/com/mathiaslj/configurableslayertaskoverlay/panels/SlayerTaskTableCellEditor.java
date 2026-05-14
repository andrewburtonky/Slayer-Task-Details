package com.mathiaslj.configurableslayertaskoverlay.panels;

import com.mathiaslj.configurableslayertaskoverlay.models.SlayerTask;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellEditor;
import lombok.Getter;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.components.FlatTextField;

public class SlayerTaskTableCellEditor extends AbstractCellEditor implements TableCellEditor
{
	private final JPanel editorComponent = new JPanel(new BorderLayout());
	@Getter
	private final FlatTextField nameInput = new FlatTextField();
	private final JPanel nameActions = new JPanel(new BorderLayout(3, 0));
	private final JTextArea save = makeTextArea("Save");
	private final JTextArea cancel = makeTextArea("Cancel");

	private SlayerTask task;
	private final ConfigManager configManager;
	private final JTable table;

	public SlayerTaskTableCellEditor(ConfigManager configManager, JTable table)
	{
		this.configManager = configManager;
		this.table = table;

		editorComponent.setOpaque(true);
		editorComponent.setBackground(ColorScheme.DARK_GRAY_COLOR);
		editorComponent.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

		nameInput.setBorder(null);
		nameInput.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		nameInput.setPreferredSize(new Dimension(0, 24));
		nameInput.getTextField().setForeground(Color.WHITE);
		nameInput.getTextField().setBorder(new EmptyBorder(0, 5, 0, 0));

		save.setPreferredSize(new Dimension(30, 10));
		save.setBorder(new EmptyBorder(8, 0, 0, 0));
		save.setFont(FontManager.getRunescapeSmallFont());
		save.setForeground(ColorScheme.PROGRESS_COMPLETE_COLOR);
		save.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e) { stopCellEditing(); }
			@Override
			public void mouseEntered(MouseEvent e) { save.setForeground(ColorScheme.PROGRESS_COMPLETE_COLOR.darker()); }
			@Override
			public void mouseExited(MouseEvent e) { save.setForeground(ColorScheme.PROGRESS_COMPLETE_COLOR); }
		});

		cancel.setPreferredSize(new Dimension(45, 10));
		cancel.setBorder(new EmptyBorder(8, 0, 0, 0));
		cancel.setFont(FontManager.getRunescapeSmallFont());
		cancel.setForeground(ColorScheme.PROGRESS_ERROR_COLOR);
		cancel.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e) { cancelCellEditing(); }
			@Override
			public void mouseEntered(MouseEvent e) { cancel.setForeground(ColorScheme.PROGRESS_ERROR_COLOR.darker()); }
			@Override
			public void mouseExited(MouseEvent e) { cancel.setForeground(ColorScheme.PROGRESS_ERROR_COLOR); }
		});

		nameActions.setOpaque(false);
		nameActions.add(save, BorderLayout.EAST);
		nameActions.add(cancel, BorderLayout.WEST);
		editorComponent.add(nameInput, BorderLayout.CENTER);
		editorComponent.add(nameActions, BorderLayout.EAST);
	}

	@Override
	public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column)
	{
		SlayerTaskListItem item = (SlayerTaskListItem) value;
		task = item.getTask();
		String existing = configManager.getConfiguration("slayer-task-notes", task.getName().toLowerCase());
		nameInput.setText(existing != null ? existing : "");
		nameInput.getTextField().selectAll();
		return editorComponent;
	}

	@Override
	public Object getCellEditorValue()
	{
		return task;
	}

	@Override
	public boolean stopCellEditing()
	{
		String newNotes = nameInput.getText().trim();
		if (!newNotes.isEmpty())
		{
			configManager.setConfiguration("slayer-task-notes", task.getName().toLowerCase(), newNotes);
		}
		else
		{
			configManager.unsetConfiguration("slayer-task-notes", task.getName().toLowerCase());
		}
		((SlayerTaskTableModel) table.getModel()).resetEditableRow();
		return super.stopCellEditing();
	}

	@Override
	public void cancelCellEditing()
	{
		((SlayerTaskTableModel) table.getModel()).resetEditableRow();
		super.cancelCellEditing();
	}

	private static JTextArea makeTextArea(String text)
	{
		JTextArea ta = new JTextArea(text);
		ta.setLineWrap(true);
		ta.setWrapStyleWord(true);
		ta.setOpaque(false);
		ta.setEditable(false);
		ta.setFocusable(false);
		ta.setBackground(null);
		ta.setBorder(new EmptyBorder(0, 0, 0, 0));
		return ta;
	}
}
