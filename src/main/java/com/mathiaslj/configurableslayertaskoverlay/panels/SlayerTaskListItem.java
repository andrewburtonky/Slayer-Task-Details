package com.mathiaslj.configurableslayertaskoverlay.panels;

import com.mathiaslj.configurableslayertaskoverlay.models.SlayerTask;
import lombok.Getter;

@Getter
public class SlayerTaskListItem
{
	private final SlayerTask task;
	private final String header;

	public SlayerTaskListItem(SlayerTask task)
	{
		this.task = task;
		this.header = null;
	}

	public SlayerTaskListItem(String header)
	{
		this.task = null;
		this.header = header;
	}

	public boolean isHeader()
	{
		return header != null;
	}
}
