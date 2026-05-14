package com.mathiaslj.configurableslayertaskoverlay.panels;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class SlayerTaskTableModel extends AbstractTableModel
{
	private static final int COLUMN_COUNT = 1;
	private int editableRow = -1;
	private List<SlayerTaskListItem> items = new ArrayList<>();

	public void setItems(List<SlayerTaskListItem> items)
	{
		this.items = items;
		fireTableDataChanged();
	}

	@Override
	public int getRowCount()
	{
		return items.size();
	}

	@Override
	public int getColumnCount()
	{
		return COLUMN_COUNT;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex)
	{
		return items.get(rowIndex);
	}

	public void setEditableRow(int row)
	{
		this.editableRow = row;
		fireTableCellUpdated(row, 0);
	}

	public void resetEditableRow()
	{
		int prev = this.editableRow;
		this.editableRow = -1;
		if (prev != -1)
		{
			fireTableCellUpdated(prev, 0);
		}
	}

	@Override
	public boolean isCellEditable(int rowIndex, int columnIndex)
	{
		return rowIndex == editableRow;
	}
}
