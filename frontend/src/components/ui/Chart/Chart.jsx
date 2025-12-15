import React from 'react';
import {
  LineChart,
  Line,
  BarChart,
  Bar,
  PieChart,
  Pie,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  Cell,
} from 'recharts';

/**
 * Chart Components
 * Enterprise-grade chart components using Recharts
 */

const COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899'];

// Line Chart
export const LineChartComponent = ({
  data,
  dataKey,
  xAxisKey = 'name',
  strokeColor = '#3b82f6',
  showGrid = true,
  showLegend = true,
  height = 300,
  ...props
}) => {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <LineChart data={data} {...props}>
        {showGrid && <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />}
        <XAxis dataKey={xAxisKey} stroke="#6b7280" />
        <YAxis stroke="#6b7280" />
        <Tooltip
          contentStyle={{
            backgroundColor: 'white',
            border: '1px solid #e5e7eb',
            borderRadius: '0.5rem',
          }}
        />
        {showLegend && <Legend />}
        <Line
          type="monotone"
          dataKey={dataKey}
          stroke={strokeColor}
          strokeWidth={2}
          dot={{ fill: strokeColor, r: 4 }}
          activeDot={{ r: 6 }}
        />
      </LineChart>
    </ResponsiveContainer>
  );
};

// Bar Chart
export const BarChartComponent = ({
  data,
  dataKey,
  xAxisKey = 'name',
  fillColor = '#3b82f6',
  showGrid = true,
  showLegend = true,
  height = 300,
  ...props
}) => {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <BarChart data={data} {...props}>
        {showGrid && <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />}
        <XAxis dataKey={xAxisKey} stroke="#6b7280" />
        <YAxis stroke="#6b7280" />
        <Tooltip
          contentStyle={{
            backgroundColor: 'white',
            border: '1px solid #e5e7eb',
            borderRadius: '0.5rem',
          }}
        />
        {showLegend && <Legend />}
        <Bar dataKey={dataKey} fill={fillColor} radius={[8, 8, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  );
};

// Pie Chart
export const PieChartComponent = ({
  data,
  dataKey = 'value',
  nameKey = 'name',
  height = 300,
  innerRadius = 0,
  outerRadius = 80,
  ...props
}) => {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <PieChart {...props}>
        <Pie
          data={data}
          cx="50%"
          cy="50%"
          labelLine={false}
          label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
          outerRadius={outerRadius}
          innerRadius={innerRadius}
          fill="#8884d8"
          dataKey={dataKey}
          nameKey={nameKey}
        >
          {data.map((entry, index) => (
            <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
          ))}
        </Pie>
        <Tooltip />
        <Legend />
      </PieChart>
    </ResponsiveContainer>
  );
};

// Area Chart
export const AreaChartComponent = ({
  data,
  dataKey,
  xAxisKey = 'name',
  fillColor = '#3b82f6',
  showGrid = true,
  showLegend = true,
  height = 300,
  ...props
}) => {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <AreaChart data={data} {...props}>
        {showGrid && <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />}
        <XAxis dataKey={xAxisKey} stroke="#6b7280" />
        <YAxis stroke="#6b7280" />
        <Tooltip
          contentStyle={{
            backgroundColor: 'white',
            border: '1px solid #e5e7eb',
            borderRadius: '0.5rem',
          }}
        />
        {showLegend && <Legend />}
        <Area
          type="monotone"
          dataKey={dataKey}
          stroke={fillColor}
          fill={fillColor}
          fillOpacity={0.6}
        />
      </AreaChart>
    </ResponsiveContainer>
  );
};

// Multi-Line Chart
export const MultiLineChart = ({
  data,
  lines,
  xAxisKey = 'name',
  showGrid = true,
  showLegend = true,
  height = 300,
  ...props
}) => {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <LineChart data={data} {...props}>
        {showGrid && <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />}
        <XAxis dataKey={xAxisKey} stroke="#6b7280" />
        <YAxis stroke="#6b7280" />
        <Tooltip
          contentStyle={{
            backgroundColor: 'white',
            border: '1px solid #e5e7eb',
            borderRadius: '0.5rem',
          }}
        />
        {showLegend && <Legend />}
        {lines.map((line, index) => (
          <Line
            key={line.dataKey}
            type="monotone"
            dataKey={line.dataKey}
            stroke={line.stroke || COLORS[index % COLORS.length]}
            strokeWidth={2}
            dot={{ fill: line.stroke || COLORS[index % COLORS.length], r: 4 }}
            activeDot={{ r: 6 }}
            name={line.name}
          />
        ))}
      </LineChart>
    </ResponsiveContainer>
  );
};

// Stacked Bar Chart
export const StackedBarChart = ({
  data,
  bars,
  xAxisKey = 'name',
  showGrid = true,
  showLegend = true,
  height = 300,
  ...props
}) => {
  return (
    <ResponsiveContainer width="100%" height={height}>
      <BarChart data={data} {...props}>
        {showGrid && <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />}
        <XAxis dataKey={xAxisKey} stroke="#6b7280" />
        <YAxis stroke="#6b7280" />
        <Tooltip
          contentStyle={{
            backgroundColor: 'white',
            border: '1px solid #e5e7eb',
            borderRadius: '0.5rem',
          }}
        />
        {showLegend && <Legend />}
        {bars.map((bar, index) => (
          <Bar
            key={bar.dataKey}
            dataKey={bar.dataKey}
            stackId="a"
            fill={bar.fill || COLORS[index % COLORS.length]}
            name={bar.name}
            radius={index === bars.length - 1 ? [8, 8, 0, 0] : [0, 0, 0, 0]}
          />
        ))}
      </BarChart>
    </ResponsiveContainer>
  );
};

export default LineChartComponent;

