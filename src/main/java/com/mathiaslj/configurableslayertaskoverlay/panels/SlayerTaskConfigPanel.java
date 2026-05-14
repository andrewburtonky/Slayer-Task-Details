package com.mathiaslj.configurableslayertaskoverlay.panels;

import com.mathiaslj.configurableslayertaskoverlay.SlayerTaskRegistry;
import com.mathiaslj.configurableslayertaskoverlay.models.SlayerTask;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import lombok.Getter;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.IconTextField;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;

public class SlayerTaskConfigPanel extends PluginPanel
{
	static final String CONFIG_GROUP_NOTES = "slayer-task-notes";
	static final String CONFIG_GROUP_COLOR = "slayer-task-color";

	@Getter
	private int hoveredRow = -1;

	private final SlayerTaskTableModel tableModel;
	private final JTable table;
	private final IconTextField searchBar;
	private List<SlayerTaskListItem> allItems = new ArrayList<>();

	private final ConfigManager configManager;
	private final SlayerTaskRegistry taskRegistry;
	private final ColorPickerManager colorPickerManager;

	public SlayerTaskConfigPanel(ConfigManager configManager, SlayerTaskRegistry taskRegistry, ColorPickerManager colorPickerManager)
	{
		super(false);
		this.configManager = configManager;
		this.taskRegistry = taskRegistry;
		this.colorPickerManager = colorPickerManager;

		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setLayout(new BorderLayout());

		tableModel = new SlayerTaskTableModel();
		table = new JTable(tableModel);
		table.setTableHeader(null);
		table.setShowGrid(false);
		table.setFocusable(false);
		table.setRowSelectionAllowed(false);

		table.setDefaultRenderer(Object.class, new SlayerTaskTableCellRenderer(this, configManager));
		table.setDefaultEditor(Object.class, new SlayerTaskTableCellEditor(configManager, table));

		table.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				int row = table.rowAtPoint(e.getPoint());
				if (row < 0) return;

				SlayerTaskListItem item = (SlayerTaskListItem) tableModel.getValueAt(row, 0);
				if (item.isHeader()) return;

				if (e.getButton() == MouseEvent.BUTTON3)
				{
					openPopup(e, row);
				}
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				if (hoveredRow != -1)
				{
					int prev = hoveredRow;
					hoveredRow = -1;
					table.repaint(table.getCellRect(prev, 0, true));
				}
			}
		});

		table.addMouseMotionListener(new MouseMotionAdapter()
		{
			@Override
			public void mouseMoved(MouseEvent e)
			{
				int row = table.rowAtPoint(e.getPoint());
				if (row != hoveredRow)
				{
					int prev = hoveredRow;
					hoveredRow = row;
					if (prev != -1) table.repaint(table.getCellRect(prev, 0, true));
					if (hoveredRow != -1) table.repaint(table.getCellRect(hoveredRow, 0, true));
				}
			}
		});

		JPanel titlePanel = new JPanel(new BorderLayout());
		titlePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		JTextArea title = makeTextArea("Slayer Task Config");
		title.setForeground(Color.WHITE);
		titlePanel.add(title, BorderLayout.WEST);

		searchBar = new IconTextField();
		searchBar.setIcon(IconTextField.Icon.SEARCH);
		searchBar.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH - 20, 30));
		searchBar.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		searchBar.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
		searchBar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener()
		{
			@Override public void insertUpdate(javax.swing.event.DocumentEvent e) { onSearchChanged(); }
			@Override public void removeUpdate(javax.swing.event.DocumentEvent e) { onSearchChanged(); }
			@Override public void changedUpdate(javax.swing.event.DocumentEvent e) { onSearchChanged(); }
		});

		JPanel searchPanel = new JPanel(new BorderLayout());
		searchPanel.setBorder(new EmptyBorder(0, 10, 10, 10));
		searchPanel.add(searchBar, BorderLayout.CENTER);

		JPanel northPanel = new JPanel(new BorderLayout());
		northPanel.add(titlePanel, BorderLayout.NORTH);
		northPanel.add(searchPanel, BorderLayout.CENTER);

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

		add(northPanel, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);

		refresh();
	}

	private void openPopup(MouseEvent e, int row)
	{
		SlayerTaskListItem item = (SlayerTaskListItem) tableModel.getValueAt(row, 0);
		SlayerTask task = item.getTask();

		JPopupMenu popup = new JPopupMenu();

		JMenuItem editNotes = new JMenuItem("Edit notes for task");
		editNotes.addActionListener(event ->
		{
			tableModel.setEditableRow(row);
			table.editCellAt(row, 0);
			Component editor = table.getEditorComponent();
			if (editor != null) editor.requestFocusInWindow();
		});
		popup.add(editNotes);

		JMenuItem editColor = new JMenuItem("Edit color for task");
		editColor.addActionListener(event -> openColorPicker(task));
		popup.add(editColor);

		String existingNotes = configManager.getConfiguration(CONFIG_GROUP_NOTES, task.getName().toLowerCase());
		if (existingNotes != null && !existingNotes.isEmpty())
		{
			JMenuItem clearNotes = new JMenuItem("Clear notes");
			clearNotes.addActionListener(event ->
			{
				configManager.unsetConfiguration(CONFIG_GROUP_NOTES, task.getName().toLowerCase());
				table.repaint();
			});
			popup.add(clearNotes);
		}

		Color existingColor = configManager.getConfiguration(CONFIG_GROUP_COLOR, task.getName().toLowerCase(), Color.class);
		if (existingColor != null)
		{
			JMenuItem clearColor = new JMenuItem("Clear color");
			clearColor.addActionListener(event ->
			{
				configManager.unsetConfiguration(CONFIG_GROUP_COLOR, task.getName().toLowerCase());
				table.repaint();
			});
			popup.add(clearColor);
		}

		popup.show(e.getComponent(), e.getX(), e.getY());
	}

	private void openColorPicker(SlayerTask task)
	{
		Color current = configManager.getConfiguration(CONFIG_GROUP_COLOR, task.getName().toLowerCase(), Color.class);
		if (current == null) current = Color.YELLOW;

		RuneliteColorPicker colorPicker = colorPickerManager.create(
			SwingUtilities.windowForComponent(this),
			current,
			"Edit Color: " + task.getName(),
			true);
		colorPicker.setLocationRelativeTo(this);
		colorPicker.setOnColorChange(c ->
		{
			configManager.setConfiguration(CONFIG_GROUP_COLOR, task.getName().toLowerCase(), c);
			table.repaint();
		});
		colorPicker.addWindowListener(new java.awt.event.WindowAdapter()
		{
			@Override
			public void windowClosing(java.awt.event.WindowEvent windowEvent)
			{
				table.repaint();
			}
		});
		colorPicker.setVisible(true);
	}

	private void onSearchChanged()
	{
		String text = searchBar.getText();
		if (text == null) text = "";
		filterTasks(text);
	}

	private void filterTasks(String searchText)
	{
		final String lowerSearch = searchText.toLowerCase().trim();
		List<SlayerTaskListItem> filtered;
		if (lowerSearch.isEmpty())
		{
			filtered = new ArrayList<>(allItems);
		}
		else
		{
			filtered = allItems.stream()
				.filter(item -> item.isHeader() || item.getTask().getName().toLowerCase().contains(lowerSearch))
				.collect(Collectors.toList());
		}
		SwingUtilities.invokeLater(() -> tableModel.setItems(filtered));
	}

	public void refresh()
	{
		List<SlayerTask> tasks = taskRegistry.getAllTasks();
		allItems = tasks.stream()
			.map(SlayerTaskListItem::new)
			.collect(Collectors.toList());
		String searchText = searchBar != null ? searchBar.getText() : "";
		filterTasks(searchText != null ? searchText : "");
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
