import React from "react";
import {Table} from 'reactstrap';

class DeviceTable extends React.Component {

    render() {
        const devices = this.props.tableData || [];
        const showUserColumn = this.props.showUserColumn || false;
        const onDeviceClick = this.props.onDeviceClick;
        const onHistoryClick = this.props.onHistoryClick;

        return (
            <Table striped hover>
                <thead>
                    <tr>
                        <th>Device Name</th>
                        <th>Maximum Consumption (kWh)</th>
                        {showUserColumn && <th>User ID</th>}
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {devices.length === 0 ? (
                        <tr>
                            <td colSpan={showUserColumn ? "4" : "3"} style={{textAlign: 'center'}}>
                                No devices found
                            </td>
                        </tr>
                    ) : (
                        devices.map(device => (
                            <tr key={device.id}>
                                <td>{device.name}</td>
                                <td>{device.maximumConsumption}</td>
                                {showUserColumn && <td>{device.userId}</td>}
                                <td>
                                    <button 
                                        className="btn btn-sm btn-secondary"
                                        onClick={() => onHistoryClick && onHistoryClick(device)}
                                        style={{marginRight: '5px'}}
                                    >
                                        History
                                    </button>
                                    <button 
                                        className="btn btn-sm btn-primary"
                                        onClick={() => onDeviceClick && onDeviceClick(device)}
                                    >
                                        Edit / Delete
                                    </button>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </Table>
        );
    }
}

export default DeviceTable;

