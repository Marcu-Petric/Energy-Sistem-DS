import React from 'react';
import { Modal, ModalHeader, ModalBody } from 'reactstrap';
import { LineChart, Line, XAxis, YAxis, Tooltip } from 'recharts';
import { getMeasurementsBySerial } from '../../monitoring/api/measurements';
import APIResponseErrorMessage from '../../commons/errorhandling/api-response-error-message';

class DeviceHistoryModal extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            measurements: [],
            isLoaded: false,
            errorStatus: 0,
            error: null
        };
    }

    componentDidUpdate(prevProps) {
        if (this.props.isOpen && !prevProps.isOpen && this.props.device) {
            this.fetchMeasurements();
        }
    }

    fetchMeasurements = () => {
        if (!this.props.device || !this.props.device.serial) {
            return;
        }

        this.setState({ isLoaded: false, errorStatus: 0, error: null });

        const endDate = new Date();
        const startDate = new Date();
        startDate.setDate(startDate.getDate() - 7);

        const startDateStr = startDate.toISOString().split('T')[0];
        const endDateStr = endDate.toISOString().split('T')[0];

        getMeasurementsBySerial(
            this.props.device.serial,
            startDateStr,
            endDateStr,
            (result, status, err) => {
                if (result !== null && status === 200) {
                    const chartData = result
                        .sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp))
                        .map(m => ({
                            time: new Date(m.timestamp).toLocaleString(),
                            value: m.value
                        }));

                    this.setState({
                        measurements: chartData,
                        isLoaded: true,
                        errorStatus: 0,
                        error: null
                    });
                } else {
                    this.setState({
                        errorStatus: status,
                        error: err,
                        isLoaded: true
                    });
                }
            }
        );
    };

    render() {
        const { isOpen, toggle, device } = this.props;
        const { measurements, isLoaded, errorStatus, error } = this.state;

        return (
            <Modal isOpen={isOpen} toggle={toggle}>
                <ModalHeader toggle={toggle}>
                    {device ? device.name : 'Device'} - Measurements
                </ModalHeader>
                <ModalBody>
                    {device && device.serial && (
                        <div>
                            {!isLoaded && <div>Loading...</div>}

                            {isLoaded && errorStatus > 0 && (
                                <APIResponseErrorMessage
                                    errorStatus={errorStatus}
                                    error={error}
                                />
                            )}

                            {isLoaded && errorStatus === 0 && measurements.length === 0 && (
                                <div>No measurements found.</div>
                            )}

                            {isLoaded && errorStatus === 0 && measurements.length > 0 && (
                                <div>
                                    <LineChart width={500} height={300} data={measurements}>
                                        <XAxis dataKey="time" />
                                        <YAxis />
                                        <Tooltip />
                                        <Line type="monotone" dataKey="value" stroke="#000" />
                                    </LineChart>
                                </div>
                            )}
                        </div>
                    )}
                </ModalBody>
            </Modal>
        );
    }
}

export default DeviceHistoryModal;

