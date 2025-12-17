package com.example.electricitybillcalculator;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.List;
import java.text.DecimalFormat;

public class BillAdapter extends ArrayAdapter<Bill> {

    private Context context;
    private List<Bill> billList;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    public BillAdapter(Context context, List<Bill> billList) {
        super(context, R.layout.item_bill, billList);
        this.context = context;
        this.billList = billList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_bill, parent, false);
            holder = new ViewHolder();

            holder.textViewMonth = convertView.findViewById(R.id.textViewMonth);
            holder.textViewUnits = convertView.findViewById(R.id.textViewUnits);
            holder.textViewFinalCost = convertView.findViewById(R.id.textViewFinalCost);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Bill bill = billList.get(position);

        holder.textViewMonth.setText(bill.getMonth());
        holder.textViewUnits.setText("Units: " + decimalFormat.format(bill.getUnitsUsed()) + " kWh");
        holder.textViewFinalCost.setText("RM " + decimalFormat.format(bill.getFinalCost()));

        return convertView;
    }

    static class ViewHolder {
        TextView textViewMonth;
        TextView textViewUnits;
        TextView textViewFinalCost;
    }
}