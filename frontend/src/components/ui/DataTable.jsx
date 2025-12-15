import React, { useState } from 'react';
import {
  ChevronUpIcon,
  ChevronDownIcon,
  ChevronLeftIcon,
  ChevronRightIcon,
} from '@heroicons/react/24/outline';

/**
 * DataTable Component
 * Enterprise-grade data table with sorting, filtering, and pagination
 */
const DataTable = ({
  columns,
  data,
  loading = false,
  onRowClick,
  onSort,
  sortColumn,
  sortDirection,
  emptyMessage = 'No data available',
  className = '',
  rowActions,
  selectable = false,
  selectedRows = [],
  onSelectRow,
  onSelectAll,
}) => {
  const [hoveredRow, setHoveredRow] = useState(null);

  const handleSort = (columnKey) => {
    if (onSort) {
      const newDirection =
        sortColumn === columnKey && sortDirection === 'asc' ? 'desc' : 'asc';
      onSort(columnKey, newDirection);
    }
  };

  const handleRowClick = (row, index) => {
    if (onRowClick) {
      onRowClick(row, index);
    }
  };

  const isRowSelected = (rowId) => {
    return selectedRows.includes(rowId);
  };

  const allSelected =
    data.length > 0 && data.every((row) => isRowSelected(row.id));

  const handleSelectAll = () => {
    if (onSelectAll) {
      if (allSelected) {
        onSelectAll([]);
      } else {
        onSelectAll(data.map((row) => row.id));
      }
    }
  };

  const handleSelectRow = (rowId, event) => {
    event.stopPropagation();
    if (onSelectRow) {
      onSelectRow(rowId);
    }
  };

  const renderCell = (column, row, rowIndex) => {
    if (column.render) {
      return column.render(row, rowIndex);
    }
    return row[column.key] || '-';
  };

  return (
    <div className={`overflow-x-auto ${className}`}>
      <table className="min-w-full divide-y divide-gray-200 dark:divide-gray-700">
        <thead className="bg-gray-50 dark:bg-gray-800">
          <tr>
            {selectable && (
              <th
                scope="col"
                className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider w-12"
              >
                <input
                  type="checkbox"
                  checked={allSelected}
                  onChange={handleSelectAll}
                  className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                />
              </th>
            )}
            {columns.map((column) => (
              <th
                key={column.key}
                scope="col"
                className={`px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider ${
                  column.sortable !== false && onSort
                    ? 'cursor-pointer hover:bg-gray-100 dark:hover:bg-gray-700'
                    : ''
                } ${column.className || ''}`}
                onClick={() =>
                  column.sortable !== false && onSort && handleSort(column.key)
                }
              >
                <div className="flex items-center space-x-1">
                  <span>{column.label}</span>
                  {column.sortable !== false && onSort && (
                    <span className="flex flex-col">
                      {sortColumn === column.key ? (
                        sortDirection === 'asc' ? (
                          <ChevronUpIcon className="h-4 w-4 text-blue-600 dark:text-blue-400" />
                        ) : (
                          <ChevronDownIcon className="h-4 w-4 text-blue-600 dark:text-blue-400" />
                        )
                      ) : (
                        <span className="flex flex-col">
                          <ChevronUpIcon className="h-3 w-3 text-gray-400 opacity-50" />
                          <ChevronDownIcon className="h-3 w-3 text-gray-400 opacity-50 -mt-1" />
                        </span>
                      )}
                    </span>
                  )}
                </div>
              </th>
            ))}
            {rowActions && (
              <th
                scope="col"
                className="px-6 py-3 text-right text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider"
              >
                Actions
              </th>
            )}
          </tr>
        </thead>
        <tbody className="bg-white dark:bg-gray-900 divide-y divide-gray-200 dark:divide-gray-700">
          {loading ? (
            <tr>
              <td
                colSpan={
                  columns.length + (selectable ? 1 : 0) + (rowActions ? 1 : 0)
                }
                className="px-6 py-12 text-center"
              >
                <div className="flex justify-center">
                  <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
                </div>
              </td>
            </tr>
          ) : data.length === 0 ? (
            <tr>
              <td
                colSpan={
                  columns.length + (selectable ? 1 : 0) + (rowActions ? 1 : 0)
                }
                className="px-6 py-12 text-center text-gray-500 dark:text-gray-400"
              >
                {emptyMessage}
              </td>
            </tr>
          ) : (
            data.map((row, rowIndex) => (
              <tr
                key={row.id || rowIndex}
                className={`${
                  onRowClick
                    ? 'cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-800'
                    : ''
                } ${
                  hoveredRow === rowIndex
                    ? 'bg-gray-50 dark:bg-gray-800'
                    : 'bg-white dark:bg-gray-900'
                } transition-colors`}
                onClick={() => handleRowClick(row, rowIndex)}
                onMouseEnter={() => setHoveredRow(rowIndex)}
                onMouseLeave={() => setHoveredRow(null)}
              >
                {selectable && (
                  <td className="px-6 py-4 whitespace-nowrap">
                    <input
                      type="checkbox"
                      checked={isRowSelected(row.id)}
                      onChange={(e) => handleSelectRow(row.id, e)}
                      className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                      onClick={(e) => e.stopPropagation()}
                    />
                  </td>
                )}
                {columns.map((column) => (
                  <td
                    key={column.key}
                    className={`px-6 py-4 whitespace-nowrap text-sm text-gray-900 dark:text-gray-100 ${
                      column.className || ''
                    }`}
                  >
                    {renderCell(column, row, rowIndex)}
                  </td>
                ))}
                {rowActions && (
                  <td
                    className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium"
                    onClick={(e) => e.stopPropagation()}
                  >
                    {rowActions(row, rowIndex)}
                  </td>
                )}
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
};

export default DataTable;

