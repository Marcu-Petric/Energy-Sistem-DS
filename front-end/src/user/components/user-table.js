import React from "react";
import Table from "../../commons/tables/table";


class UserTable extends React.Component {

    constructor(props) {
        super(props);
        this.state = {
            tableData: this.props.tableData
        };
    }

    componentDidUpdate(prevProps) {
        // Update tableData if props change
        if (this.props.tableData !== prevProps.tableData) {
            this.setState({
                tableData: this.props.tableData
            });
        }
    }

    render() {
        const isAdmin = this.props.isAdmin;
        const onUserClick = this.props.onUserClick;

        // Define columns based on admin status
        const columns = [
            {
                Header: 'Name',
                accessor: 'name',
            },
            {
                Header: 'Birthdate',
                accessor: 'birthdate',
            }
        ];

        // Add Actions column for admins
        if (isAdmin) {
            columns.push({
                Header: 'Actions',
                accessor: 'id',
                sortable: false,
                filterable: false,
                Cell: (row) => (
                    <button 
                        className="btn btn-sm btn-primary"
                        onClick={() => onUserClick && onUserClick(row.original)}
                    >
                        Edit / Delete
                    </button>
                )
            });
        }

        const filters = [
            {
                accessor: 'name',
            }
        ];

        return (
            <Table
                data={this.state.tableData}
                columns={columns}
                search={filters}
                pageSize={5}
            />
        )
    }
}

export default UserTable;