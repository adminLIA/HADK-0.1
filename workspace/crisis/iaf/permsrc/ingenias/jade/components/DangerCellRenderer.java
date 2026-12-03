package ingenias.jade.components;



import java.awt.Component;
import java.awt.Color;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
public class DangerCellRenderer extends DefaultTableCellRenderer 
{
	//public Color COLOR_INFECTED = Color.RED;
	//public Color COLOR_NOT_INFECTED = Color.WHITE;
	//public Color COLOR_INFECTED = new Color(1,0,0,0.8f);	
	public Color COLOR_INFECTED_BG = new Color(1,0,0,0.8f);
	public Color COLOR_INFECTED_FG = new Color(1,1,1,0.0f);	
	public Color COLOR_NOT_INFECTED = new Color(1,1,1,0f);

	
    public Component getTableCellRendererComponent
       (JTable table, Object value, boolean isSelected,
       boolean hasFocus, int row, int column) 
    {
        Component cell = super.getTableCellRendererComponent
           (table, value, isSelected, hasFocus, row, column);
        if( value instanceof Boolean )
        {
            Boolean bvalue = (Boolean) value;
            if( bvalue.booleanValue())
            {
                cell.setBackground(COLOR_INFECTED_BG);
            	//cell.setBackground(COLOR_INFECTED);
                // You can also customise the Font and Foreground this way
                //cell.setForeground(COLOR_INFECTED);
                cell.setForeground(COLOR_INFECTED_FG);
                // cell.setFont();
            }
            else
            {
            	cell.setBackground(COLOR_NOT_INFECTED );
                cell.setForeground(COLOR_NOT_INFECTED);
                
                
                
            }
        }
        return cell;
    }
}
